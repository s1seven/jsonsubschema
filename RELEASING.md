# Releasing the npm and Maven packages

Two workflows build the packages. By default, they do nothing else, and the results can be downloaded from the workflow run.
With the option `publish`, which only has an effect on `master`, they also submit the package. Even then, a maintainer has
to approve it before it becomes public. Published versions can neither be changed nor reused.

The Python package has its own workflow, which runs when a release is created on GitHub. So do not create GitHub releases
for the other two, but only tags.

## Every release

1. Set the version in `typescript/package.json` (with `npm version --no-git-tag-version`) or in `java/pom.xml` and
   `java/README.md`, and merge it into `master`.
2. Run "Release npm package" or "Release Maven package" on `master` with `publish`.
3. Check and approve the package in the tab "Staged Packages" on [npmjs.com](https://www.npmjs.com), or publish the
   deployment on [central.sonatype.com](https://central.sonatype.com/publishing/deployments).
4. Tag the commit as `typescript-v<version>` or `java-v<version>`.

## Setup for npm

1. Create an account with two-factor authentication.
2. Trusted publishing is configured in the settings of a package, so submit the first version by hand:
   ```bash
   cd typescript
   npm ci
   npm login
   npm stage publish
   ```
   Beware that this already makes a placeholder with the version `0.0.0-stage` public, and thereby takes the name. Then
   approve the package. This needs npm 11.15 or higher.
3. Create the environment `npm` in the settings of the GitHub repository, with required reviewers.
4. Add a trusted publisher in the settings of the package on npmjs.com: this repository, the workflow `release-npm.yml`, and
   the environment `npm`. It expires if it is not used within two days, so do this right before the second release.

`repository.url` in `package.json` has to match the GitHub repository.

## Setup for Maven Central

1. Create an account on [central.sonatype.com](https://central.sonatype.com), and register the namespace `com.s1seven`. It is
   verified by a DNS TXT record of `s1seven.com` with the key that is shown there.
2. Create a GPG key with a passphrase, and send its public key to a key server:
   ```bash
   gpg --full-generate-key
   gpg --keyserver keyserver.ubuntu.com --send-keys <key ID>
   ```
   The primary key has to sign, not a subkey. The name and email address of the key become public.
3. Generate a user token on central.sonatype.com.
4. Create the environment `maven-central` in the settings of the GitHub repository, with required reviewers and these secrets:
   * `CENTRAL_USERNAME` and `CENTRAL_PASSWORD`: the two parts of the user token
   * `MAVEN_GPG_KEY`: the output of `gpg --armor --export-secret-keys <key ID>`
   * `MAVEN_GPG_PASSPHRASE`: the passphrase of the key
