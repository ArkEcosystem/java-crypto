# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/)
and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

## 3.0.0 - 2026-12-17

### Added
- Add Support for the Core BLS Public Key Registration Transaction Type
- Add `BlsPublicKey.fromPassphrase` to derive Mainsail validator BLS public keys (Java 11+, optional `foundation.icon:blst-java` dependency)

### Removed
- **Breaking:** Removed the HTLC Lock, Claim and Refund transaction types, including their builders, assets and `HtlcLockExpirationType`

### Changed
- **Breaking:** Utility classes (`Schnorr`, `Network`, `Base58`, `Hex`, `Address`, `PrivateKey`, `PublicKey`, `WIF`) are now `final` and can no longer be instantiated
- **Breaking:** Upgraded bitcoinj-core from 0.15.8 to 0.17.1, now exposed as an `api` dependency
- Upgraded Gson from 2.8.6 to 2.15.0 and Guava from 30.1.1 to 33.8.0
- Compiled with `--release 8`, so the library is guaranteed to run on Java 8 and newer
- Publishing now goes through the Maven Central Portal

## 1.0.0 - 2020-02-11

### Changed
- Upgrade Dependencies

### Added
- Add Support for new Core v2.6 Transaction Types

## 0.1.6 - 2019-10-15

### Changed
- Downgrade bitcoinj-core to 0.14.7

## 0.1.5 - 2019-10-07

### Changed
- Updated dependencies

## 0.1.4 - 2019-11-06

### Fixed
- Support 255 bytes vendor fields

## 0.1.3 - 2019-25-04

### Fixed
- Adjusted the JSON to Java Object conversion to support stricter incoming validation on the core.

## 0.1.2 - 2018-12-11

### Changed
- Set `network` field on transaction

## 0.1.1 - 2018-12-11

### Fixed

- Construct the correct JSON representation of transactions
- Return the correct transaction type for `MultiSignatureRegistration`
- Properly cast slot times to integer
- Set the version on `AbstractTransaction`

## 0.1.0 - 2018-10-08

- Initial Release
