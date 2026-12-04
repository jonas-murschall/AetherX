# AetherX

AetherX is a personal fork of [Element X Android](https://github.com/element-hq/element-x-android), the next-generation [Matrix](https://matrix.org/) client by [Element](https://element.io/). I'm building it with Grok Build to explore my own design and UX ideas on top of a solid, open messaging foundation.

> **Status:** Work in progress. AetherX is not finished, not published in any app store, and not affiliated with or endorsed by Element.

## What's different from Element X

- **Own branding:** AetherX name, app identity and application ID `de.aether.x`, so it can be installed alongside the official Element X app.
- **AetherGlass design library:** a custom UI module (`libraries/aetherglass`) for the AetherX look.
- **Redesigned chat screens:** reworked chat design built on that library.
- **German-first texts:** customized German string overrides.

Everything else, including the Matrix protocol, encryption and the [Matrix Rust SDK](https://github.com/matrix-org/matrix-rust-sdk) underneath, comes from Element X.

## Tech stack

- Kotlin and [Jetpack Compose](https://developer.android.com/jetpack/compose) for the UI
- [Matrix Rust SDK](https://github.com/matrix-org/matrix-rust-sdk) through an FFI layer
- [Appyx](https://github.com/bumble-tech/appyx) for navigation
- Minimum SDK 24 (Android 7.0)

## Build instructions

1. Clone the repository:
   ```
   git clone https://github.com/jonas-murschall/AetherX.git
   ```
2. Open the project in Android Studio.
3. Select the `app` run configuration (the project also contains sample apps) and build.

Some binary assets (documentation images and test files) are stored with [Git LFS](https://git-lfs.com/). Install it before cloning if you need them.

## Credits

AetherX would not exist without the work of the Element team and the Matrix community. All credit for the original app goes to them: [element-hq/element-x-android](https://github.com/element-hq/element-x-android).

Bugs in AetherX are my own. Please don't report them to Element.

## Copyright and License

AetherX modifications: Copyright (c) 2026 Jonas Murschall.

Based on Element X Android:
Copyright (c) 2025 Element Creations Ltd.
Copyright (c) 2022 - 2025 New Vector Ltd.

AetherX is distributed under the terms of the GNU Affero General Public License, version 3 or (at your option) any later version. See [LICENSE](LICENSE) for the full text.

Element X Android is dual licensed by Element Creations Ltd. This fork uses it under the AGPL option only and is not covered by any Element Commercial License.

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.