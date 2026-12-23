# Bramble

Bramble is a free and open-source mixin-based injection hacked client using the Fabric API for Minecraft.

It is a modified version of [LiquidBounce](https://github.com/CCBlueX/LiquidBounce) by CCBlueX and is not run by them.
The internal names (`net.ccbluex.liquidbounce`, the mod id `liquidbounce`, the `LiquidBounce` folder of the game) stay
as they are, so that existing configs, add-ons and themes keep working.

## External services

Accounts, cosmetics, the marketplace, online configs, the client chat, log uploads and proxies are services of CCBlueX.
Bramble has none of its own: these features depend on them and open their pages.

## License

This project is subject to the [GNU General Public License v3.0](https://www.gnu.org/licenses/gpl-3.0.en.html). This
does only apply for source code located directly in this clean repository. During the development and compilation
process, additional source code may be used to which we have obtained no rights. Such code is not covered by the GPL
license.

For those who are unfamiliar with the license, here is a summary of its main points. This is by no means legal advice
nor legally binding.

*Actions that you are allowed to do:*

- Use
- Share
- Modify

*If you do decide to use ANY code from the source:*

- **You must disclose the source code of your modified work and the source code you took from this project. This means
  you are not allowed to use code from this project (even partially) in a closed-source (or even obfuscated)
  application.**
- **Your modified application must also be licensed under the GPL**

## Setting up a Workspace

Bramble uses Gradle; to make sure that it is installed properly, you can
check [Gradle's website](https://gradle.org/install/). It also requires [Node.js](https://nodejs.org) to be installed for
our [theme](src-theme).

1. Run `./gradlew genSources` for better development experience (Optional).
2. Open the folder as a Gradle project in your preferred IDE.
3. Run the client. (`./gradlew runClient`)

## Publishing a version

Bramble Launcher installs the client from the releases of a public GitHub repository. Put its name, `owner/name`, in
`releases_repository` in [gradle.properties](gradle.properties) and in `RELEASES_REPOSITORY` of the launcher.

A release needs two files, the client and the list of what it starts with:

- **On GitHub:** Actions > Release > Run workflow. It builds the version in `gradle.properties` and publishes it.
- **By hand:** run `./gradlew releaseFiles`, create a release tagged `v` and the version (`v0.43.0`), and attach both
  files of `build/release`.

Raise `mod_version` for every release. Add-ons compare it with the LiquidBounce version they were made for, so keep the
numbers of the version Bramble is based on. The GPL asks for the source of every version you publish: the repository, or
the tag of the release, has to contain it.

## Additional libraries

### Mixins

Mixins can be used to modify classes at runtime before they are loaded. Bramble uses it to inject its code into the
Minecraft client. This way, none of Mojang's copyrighted code is shipped. If you want to learn more about it, check out
its [Documentation](https://docs.spongepowered.org/5.1.0/en/plugin/internals/mixins.html).

## Credits

LiquidBounce, the original project, is made by:

**CCBlueX**  
Vahrenwalder Str. 269A
30179 Hanover
Germany

**Owner of the original project:** Marco Beyer
