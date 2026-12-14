"""Bump the versions in build.gradle and the Gradle wrapper to their latest releases.

Run from the project root. Updates stay within the current major version (e.g. 5.x stays
on 5.x, 0.17.x stays on 0.17.x), as a new major can drop a Java version we still support.
Run `./gradlew wrapper` afterwards to regenerate the wrapper scripts and jar. Exits with 1
if any version lookup fails.
"""
import json
import re
import sys
import xml.etree.ElementTree as ET
from functools import lru_cache
from pathlib import Path
from urllib.request import urlopen

BUILD_PATH = Path('build.gradle')
WRAPPER_PATH = Path('gradle/wrapper/gradle-wrapper.properties')

MAVEN_CENTRAL = 'https://repo1.maven.org/maven2'
PLUGIN_PORTAL = 'https://plugins.gradle.org/m2'
GRADLE_VERSIONS = 'https://services.gradle.org/versions/all'

# 'group:artifact:version', including inside platform(...)
COORDINATE_PATTERN = re.compile(
    r"(?P<quote>['\"])(?P<group>[\w.-]+):(?P<artifact>[\w.-]+):(?P<version>[\w.-]+)(?P=quote)"
)
# id 'plugin.id' version 'x.y.z'
PLUGIN_PATTERN = re.compile(
    r"id\s+(?P<q1>['\"])(?P<id>[\w.-]+)(?P=q1)\s+version\s+(?P<q2>['\"])(?P<version>[\w.-]+)(?P=q2)"
)
# Tools that are configured with a bare version rather than a coordinate
TOOL_PATTERNS = {
    'com.google.googlejavaformat:google-java-format': re.compile(
        r"googleJavaFormat\(\s*(?P<quote>['\"])(?P<version>[\w.-]+)(?P=quote)"
    ),
    'org.jacoco:org.jacoco.agent': re.compile(
        r"jacoco\s*\{[^}]*?toolVersion\s*=\s*(?P<quote>['\"])(?P<version>[\w.-]+)(?P=quote)"
    ),
}
GRADLE_VERSION_PATTERN = re.compile(r"(gradleVersion\s*=\s*['\"])[\w.-]+(['\"])")
DISTRIBUTION_PATTERN = re.compile(r"(distributions/gradle-)(?P<version>[\w.-]+?)(-(?:bin|all)\.zip)")
VERSION_PATTERN = re.compile(r'^(?P<numbers>\d+(?:\.\d+)*)(?P<suffix>.*)$')


def parse_version(version):
    match = VERSION_PATTERN.match(version)
    if match is None:
        return None, None

    return tuple(int(part) for part in match['numbers'].split('.')), match['suffix']


def major_key(numbers):
    """The leading parts that must not change, e.g. (5,) for 5.14.5 and (0, 17) for 0.17.1."""
    for index, number in enumerate(numbers):
        if number != 0:
            return numbers[:index + 1]

    return numbers


def latest_version(current, candidates):
    """The newest candidate in the same major with the same suffix (e.g. -jre), or current.

    Requiring the same suffix also skips pre-releases such as -rc1 or -M2.
    """
    current_numbers, current_suffix = parse_version(current)
    if current_numbers is None:
        return current

    key = major_key(current_numbers)
    best_numbers, best = current_numbers, current
    for candidate in candidates:
        numbers, suffix = parse_version(candidate)
        if numbers is None or suffix != current_suffix or numbers[:len(key)] != key:
            continue

        if numbers > best_numbers:
            best_numbers, best = numbers, candidate

    return best


def with_version(match, version):
    """The matched text with its version group replaced."""
    start, end = match.start('version') - match.start(), match.end('version') - match.start()

    return match[0][:start] + version + match[0][end:]


def fetch(url):
    with urlopen(url, timeout=30) as response:
        return response.read()


@lru_cache(maxsize=None)
def maven_versions(repository, group, artifact):
    url = f"{repository}/{group.replace('.', '/')}/{artifact}/maven-metadata.xml"
    metadata = ET.fromstring(fetch(url))

    return tuple(element.text for element in metadata.iter('version'))


def gradle_versions():
    return [
        release['version']
        for release in json.loads(fetch(GRADLE_VERSIONS))
        if not (release['snapshot'] or release['nightly'] or release['rcFor']
                or release['milestoneFor'] or release['broken'])
    ]


class Updater:
    def __init__(self):
        self.failed = False

    def bump(self, name, current, lookup):
        try:
            latest = latest_version(current, lookup())
        except (OSError, ET.ParseError, ValueError) as error:
            # Report every lookup that fails rather than stopping at the first one
            print(f'::error::Could not look up {name}: {error}')
            self.failed = True
            return current

        if latest != current:
            print(f'{name}: {current} -> {latest}')

        return latest

    def bump_coordinate(self, match):
        group, artifact = match['group'], match['artifact']

        return with_version(match, self.bump(
            f'{group}:{artifact}',
            match['version'],
            lambda: maven_versions(MAVEN_CENTRAL, group, artifact),
        ))

    def bump_plugin(self, match):
        plugin_id = match['id']

        return with_version(match, self.bump(
            plugin_id,
            match['version'],
            lambda: maven_versions(PLUGIN_PORTAL, plugin_id, f'{plugin_id}.gradle.plugin'),
        ))

    def bump_tool(self, coordinate):
        group, artifact = coordinate.split(':')

        return lambda match: with_version(match, self.bump(
            coordinate,
            match['version'],
            lambda: maven_versions(MAVEN_CENTRAL, group, artifact),
        ))

    def update_build(self, build):
        build = COORDINATE_PATTERN.sub(self.bump_coordinate, build)
        build = PLUGIN_PATTERN.sub(self.bump_plugin, build)
        for coordinate, pattern in TOOL_PATTERNS.items():
            build = pattern.sub(self.bump_tool(coordinate), build)

        return build

    def update_gradle(self, build, wrapper):
        """Bump the wrapper's Gradle version, and keep build.gradle's gradleVersion in step."""
        match = DISTRIBUTION_PATTERN.search(wrapper)
        if match is None:
            return build, wrapper

        version = self.bump('gradle', match['version'], gradle_versions)
        wrapper = DISTRIBUTION_PATTERN.sub(rf'\g<1>{version}\g<3>', wrapper)
        build = GRADLE_VERSION_PATTERN.sub(rf'\g<1>{version}\g<2>', build)

        return build, wrapper


def main():
    updater = Updater()
    build = updater.update_build(BUILD_PATH.read_text())

    if WRAPPER_PATH.exists():
        build, wrapper = updater.update_gradle(build, WRAPPER_PATH.read_text())
        WRAPPER_PATH.write_text(wrapper)

    BUILD_PATH.write_text(build)

    return 1 if updater.failed else 0


if __name__ == '__main__':
    sys.exit(main())
