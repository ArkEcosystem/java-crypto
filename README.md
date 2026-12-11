# Ark Java - Crypto

<p align="center">
    <img src="./banner.png" />
</p>

> A simple Cryptography Implementation in Java for the Ark Blockchain.

[![Build Status](https://badgen.now.sh/circleci/github/ArkEcosystem/java-crypto)](https://circleci.com/gh/ArkEcosystem/java-crypto)
[![Codecov](https://badgen.now.sh/codecov/c/github/arkecosystem/java-crypto)](https://codecov.io/gh/arkecosystem/java-crypto)
[![Latest Version](https://badgen.now.sh/github/release/ArkEcosystem/java-crypto)](https://github.com/ArkEcosystem/java-crypto/releases)
[![License: MIT](https://badgen.now.sh/badge/license/MIT/green)](https://opensource.org/licenses/MIT)

> Lead Maintainer: [Joshua Noack](https://github.com/supaiku0)

## Documentation

You can find installation instructions and detailed instructions on how to use this package at the [dedicated documentation site](https://docs.ark.io/sdk/cryptography/java.html).

### BLS Public Keys

`BlsPublicKey.fromPassphrase` and the `BlsPublicKeyRegistrationBuilder` passphrase methods derive the same BLS public key as Mainsail does for a validator mnemonic. They need Java 11+ and the optional `foundation.icon:blst-java` dependency:

```groovy
implementation 'foundation.icon:blst-java:0.3.2'
```

Registering a BLS public key given as hex works on every supported Java version without it.

## Security

If you discover a security vulnerability within this package, please send an e-mail to security@ark.io. All security vulnerabilities will be promptly addressed.

## Credits

This project exists thanks to all the people who [contribute](../../contributors).

## License

[MIT](LICENSE) © [ARK Ecosystem](https://ark.io)
