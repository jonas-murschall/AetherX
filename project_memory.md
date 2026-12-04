# project_memory.md — Aether X

Stand: 2026-11-27 (Europe/Berlin), Handbuch für die Weiterarbeit. Alle Phasen inkl. Plus=Nav-Bar Yuno-Chrome, Chrome-Sync Datum/Jump, Overflow-Position, Backdrop-Fix, Chat/Raum-Profil sind unten. Diese Datei bei jeder Antwort zuerst lesen und am Ende detailliert fortschreiben. Der Abschnitt „Weiterarbeit“ ist der gültige Einstieg.

## Master-Prompt (1:1)

```
Du arbeitest ab jetzt ausschließlich im Projektordner:

G:\4_Grok Projekte\AetherX

Das ist ein Fork von Element X Android. Die App heißt ab jetzt "Aether X".

WICHTIGE REGELN:
- Nur in diesem Ordner arbeiten.
- Große Downloads / Caches möglichst unter G:\0_Dependencies\Android\ halten.
- Lege / aktualisiere eine project_memory.md im Projektroot.
- Am Anfang jeder Antwort die project_memory.md lesen.
- Am Ende jeder Antwort die project_memory.md sehr detailliert aktualisieren.
- Die komplette Master-Prompt 1:1 in die project_memory.md kopieren.

ZIELE:
- App-Name überall auf "Aether X" ändern (UI-Texte, About, Settings, Notifications usw.).
- applicationId / Paketname ändern (z. B. auf de.aether.x), damit die App parallel zu Element X installiert werden kann.
- Verifizierung nur noch über Recovery Key. Den Flow „mit anderem Gerät verifizieren“ entfernen oder komplett ausblenden. Login + Recovery Key soll direkt und zuverlässig funktionieren.
- Design an Yuno (https://github.com/danielkanan/Yuno) orientieren. Wichtige Dateien:
  - app/src/main/java/com/yuno/floatingtabbar/FloatingTabBar.kt
  - app/src/main/java/com/yuno/floatingtabbar/GlassSelectionPill.kt
  Die normale Version soll floating + transparent sein. Liquid Glass (animierte Auswahl-Pille) soll optional über eine Einstellung in den Settings aktivierbar sein.
- Settings komplett neu gestalten (das aktuelle Element-X-Settings-Design ersetzen).
- Performance mindestens so gut wie Element X, möglichst besser.
- Alle Kernfunktionen von Element X behalten (Sync, E2EE, Medien, Calls, Threads, Spaces usw.).

Erstelle jetzt nur die Grundstruktur-Anpassungen (Name, applicationId, project_memory.md, erste Hinweise zur Verifizierung und zum Design). Noch keine großen UI-Umbauten.
```

## Arbeitsregeln für dieses Repo

- Einziger Arbeitsordner: `G:\4_Grok Projekte\AetherX`. Nichts daneben ändern, außer Caches unter `G:\0_Dependencies\Android\`.
- Große Downloads und Gradle-/Android-Caches möglichst nach `G:\0_Dependencies\Android\` legen. Bestehende Caches im Benutzerprofil nicht umziehen, sonst lädt Gradle alles neu. Vor einem Gradle-Lauf, der neu laden muss: `GRADLE_USER_HOME=G:\0_Dependencies\Android\gradle`. SDK bleibt das bereits installierte Android-SDK.
- Upstream-Konventionen aus `AGENTS.md` gelten weiter: Timber statt `android.util.Log`, keine Secrets loggen, `localazy.xml` nicht von Hand editieren, neue englische Strings nach `temporary.xml`, Compound-Komponenten, Appyx + Molecule, Metro-DI.
- `localazy.xml` und die `translations.xml` der Bibliotheken wurden in diesem Schritt nicht angefasst. Marken-Overrides liegen im App-Modul und gewinnen beim Resource-Merge für denselben Namen und dieselbe Locale.
- Keine Kotlin-Paketverschiebung `io.element.android` → `de.aether.x`. Das wäre ein Umbau des gesamten Baums und ist für die Parallelinstallation nicht nötig.
- Die Home-Leiste ist schwebend. Ab Android 12 unscharf (Liquid Glass Home aus) bzw. eine echte Linse (Liquid Glass Home an). Der Chat hat diese Leiste nicht. Analytics und Labs bleiben aus der Settings-Liste. About zeigt Aether X. Settings-Root ist im Yuno-Stil (floating inset cards, getrennte Top-Chips). Plus öffnet ein Glasmenü statt Vollbild-Start-Chat. Zwei unabhängige Liquid-Glass-Schalter: Home und Settings.
- Compile der geänderten Module (`preferences:impl`, `home:impl`, `preferences:test/impl`) ist grün (2026-11-24). Ein `assembleDebug` und ein Login auf einem Gerät stehen aus.

## Weiterarbeit (gültig, 2026-11-27 — Plus = Nav-Bar Chrome 1:1 Yuno)

Hier anfangen. Die älteren Abschnitte bleiben das Protokoll, falls ein Detail fehlt.

### Plus = Nav-Bar Chrome 1:1 Yuno (2026-11-27, Europe/Berlin ~21:40)

Abgleich mit Yuno `GlassNav.kt` / `NavBar.kt` / `FloatingTabBar.ExpandedStandaloneTab` / `LiquidGlass.kt`:

1. **`yunoLiquidBar`:** wie GlassNav `tabBarContentModifier` — nur `clip` + `liquidGlass` (kein opaker Underlay).
2. **`yunoBlurredBar`:** wie `NavBar.navBarSurface` — filled capsule first, Blur/Tint 0.72, Haarstrich, optional 12 dp Shadow.
3. **Plus-Button:** dieselbe Surface direkt auf dem Kreis (`yunoLiquidBar`/`yunoBlurredBar(CircleShape)`), nicht als nested Underlay — analog ExpandedStandaloneTab.
4. **Plus-Menü (`AetherStartChatMenu`):** ebenfalls `yunoLiquidBar`/`yunoBlurredBar` statt `yunoMenu*` — gleicher Chrome wie Tab-Kapsel/Plus.
5. Compile aetherglass / home — **BUILD SUCCESSFUL** (~21:40 Europe/Berlin).

### Chrome-Sync Datum/Jump + Plus Frost (weiter gültig, 2026-11-27 ~21:20)

1. **Datums-Trenner / Jump-to-Bottom vs. Karten:**
   - `chromeVisible` steuert animierte Offsets (240 ms ein / 220 ms aus, sync mit TopBar/Composer).
   - Datum: Top-Pad `56.dp` → `8.dp` wenn Karten weg (rutscht in den Kartenbereich unter StatusBar).
   - Jump-to-Bottom: Bottom-Pad `88.dp` → `20.dp` wenn Composer weg.
   - `MessagesView` → `MessagesViewContent` → `TimelineView` / `TimelineScrollHelper` / `floatingDateTopOffset`.
2. **Plus ohne Liquid Glass:** `yunoBlurredBar` ohne opaken Underlay (nur Haze-Tint + Blur); Plus nutzt dieselbe `matchParentSize` + `yunoBlurredBar`/`yunoLiquidBar`-Schicht wie die Tab-Capsule.
3. Compile aetherglass / home / messages — **BUILD SUCCESSFUL** (~21:20 Europe/Berlin).

### Overflow-Position + Plus Liquid Glass (weiter gültig, 2026-11-27 ~20:45)

1. **Bearbeiten-Menü Position:** `AetherGlassPopupMenu` ist kein TopEnd-Corner-Align mehr. Es nimmt `anchorBoundsInWindow` (Overflow-Chip), legt das Panel **unter** den Chip (rechtsbündig), clamped mit Screen-Margins; falls unten kein Platz → flip oberhalb. Raumprofil meldet Chip-Bounds via `onGloballyPositioned`.
2. **Plus-Menü Liquid Glass:** `yunoMenuLiquid` nutzt wieder das **volle Bar-Rezept** (`yunoLiquidBar`/`liquidGlass`: Vibrancy, Blur, Lens + Chromatic Aberration, Highlight) und sampelt `LocalAppBackdrop` wie die untere Leiste. Frost-Menüs bleiben auf Snapshot (`LocalGlassMenuBackdrop`).
3. Compile aetherglass / home / messages / roomdetails — **BUILD SUCCESSFUL** (~20:45 Europe/Berlin).

### Liquid-Glass-Menüs: echtes Bild hinter dem Glas (weiter gültig, 2026-11-27 ~20:15)

**Problem:** Nach der Open-Animation zeigte der Blur/Glas-Effekt oft verzerrten, falschen oder alten Inhalt (Popup = zweites Fenster; Live-`LayerBackdrop` + Scale-Animation; Snapshot auf Scroll-Content-Höhe statt Viewport).

**Fix-Muster (gilt für alle Glas-Menüs):**
1. **`SnapshotBackdrop`** + `snapshotBackdropSource` auf dem **viewport-großen** Seiteninhalt (nicht auf Scroll-Column-Höhe).
2. **`LocalGlassMenuBackdrop`** liefert den Still an `yunoMenuLiquid` / `yunoMenuFrost` (Fallback: `LocalAppBackdrop`).
3. **`CaptureGlassMenuSnapshot(active=…)`** nimmt beim Öffnen einen Still (1 Settle-Frame + warten bis Bitmap da).
4. Menüs **`awaitGlassMenuStill`** bevor Grow-In startet — Glas startet nie auf leerem/verzerrtem Sample.
5. **Scale-Undo** in `LayerBackdrop` + `SnapshotBackdrop` (`SCALE_PROBE_PX`) — Panel-Scale verzerrt den Sample nicht.
6. **Kein Android-`Popup`** für Glas-Menüs (zweites Fenster kann Backdrop nicht korrekt sampeln) — In-Window-Overlay.

**Stellen:**
| Menü | Datei | Snapshot-Quelle |
| :--- | :--- | :--- |
| Home Plus (`AetherStartChatMenu`) | `HomeView` + `AetherStartChatMenu` | Content-Box (Room-List) |
| Chat Attachments (`AetherAttachmentsMenu`) | `MessagesView` + `AetherAttachmentsMenu` | Timeline-Box; `menuSnapshot` an `MessagesViewContent` durchgereicht |
| Raumprofil Overflow (`AetherGlassPopupMenu`) | `RoomDetailsView` | Viewport-`Box` um Scroll-Column; Menü full-screen Overlay außerhalb Record-Tree |

**Neue/geänderte APIs (`libraries/aetherglass`):**
- `LocalGlassMenuBackdrop`, `CaptureGlassMenuSnapshot`, `awaitGlassMenuStill`
- `AetherGlassPopupMenu` = In-Window (kein `Popup`), wartet auf Still
- Scale-Probe-Undo in Snapshot- und Layer-Backdrop

**Compile:** `aetherglass` / `home:impl` / `messages:impl` / `roomdetails:impl` — **BUILD SUCCESSFUL** (2026-11-27 ~20:15 Europe/Berlin).

### Polish (weiter gültig, 2026-11-27, Europe/Berlin ~19:20)

1. **Scroll-Hide später:** Hide erst nach Verlassen der Live-Kante (~128 dp) und kumuliert ~200 dp; Item-Sprünge zählen nur moderat. Zurück bleibt.
2. **Chat-Designs:** Katalog nur noch **Default + Custom-Foto**. Alte Theme-IDs fallen via `byId` auf Default.
3. **Edit-Sheet:** Spring-Open, Titel scrollt mit Inhalt (kein Sticky-Header/keine Linie), Scrim+Sheet enden oberhalb der Gesten-Nav (Inset frei), floating Save.
4. **Deutsch:** `values-de` für Chat-Design/Edit-Strings (designsystem), Raumprofil-Look, Liquid-Glass inkl. Raumprofile, Drag-Handle-A11y.
5. Compile designsystem / roomdetails(edit) / messages / preferences — **BUILD SUCCESSFUL** (2026-11-27 ~19:20 Europe/Berlin).

### Chat / Edit-Sheet Basis (weiter gültig, 2026-11-27 ~15:00)

1. Custom-BG Change/Remove; Clear → Default.
2. Bubbles cleaner (22 dp).
3. Edit als Overlay über Raum-Profil; Dismiss verwirft; Save speichert+schließt.
4. Composer-Auto-Farben inkl. Custom-Foto-Sampling.
5. Chrome hide-on-scroll (jetzt verzögert, s. oben).

### Raum-Profil-Crash (weiter gültig, 2026-11-26)

Picker nur in `RoomDetailsNode.View`, nicht im Molecule-Presenter. Soft Top-Blur bleibt.

### Chat + Raum-Bearbeitung (Basis, weiter gültig)

1. **Drei-Punkte-Menü:** `AetherGlassPopupMenu` öffnet/schließt mit Scale+Fade (TransformOrigin top-end).
2. **Bearbeiten = Sheet:** `RoomDetailsEditView` ist kein Scaffold-Fullscreen mehr, sondern floating Bottom-Sheet (Emoji-Sheet-Muster: Scrim, Slide-up, Drag-Handle). Inhalt: Avatar, Name, Topic, `ChatDesignPicker`, Save. Navigation zu Edit-Node bleibt; UI ist Sheet.
3. **Bubbles:** Radius 12→20 dp; Sender-Name klarer gepaddet; Media-Timestamp auf dunklem Pill (`Color.Black 0.55`) mit weißer Schrift (`onMediaOverlay`).
4. **Composer-Kontrast:** `LocalChatComposerColors` / `composerColorsForDesign` — Textfeld-Placeholder + Plus/Send-Icons passen sich dem Chat-Design-Backdrop an.
5. **Custom-Foto-Hintergrund:** Catalog-Theme `custom`; `RoomChatDesignStore.customBackgroundUriFlow` + `setCustomBackgroundUri`. Galerie = `registerGalleryPicker` (gleicher System-Picker wie Plus → Foto/Video). Bild wird nach `filesDir/chat_backgrounds/` kopiert. Picker im Raum-Profil und im Edit-Sheet.
6. **Top-Blur:** `AetherTopEdgeBlur` unter Statusleiste in Chat und Raum-Profil (leichter Frost/Blur + Verlauf).
7. Compile: designsystem, aetherglass, textcomposer, messages:impl, roomdetails:impl, roomdetailsedit:impl — **BUILD SUCCESSFUL**.

### Visuelle Fixes (weiter gültig)

1. Bubbles: `bubbleColor` + `otherBubbleColor`; Luminanz-Textfarben.
2. Chat unten edge-to-edge; Composer trägt Nav-Insets.
3. Raum-Profil: Overlay-Chrome, kein weißer Strip unter den Karten.

### Raum-Profil (weiter gültig)

1. **Kein Bottom-Sheet.** Raumname → Vollbild `RoomDetailsView`.
2. **Chrome:** Overlay Back + Overflow (`AetherGlassNavChip`); Edit = `AetherGlassPopupMenu`.
3. **Pref `roomProfilesLiquidGlass`.**
4. **Chatdesign** im Profil (`ChatDesignPicker`); Catalog Featured/Nature/Mood/Animated.
5. **M3 Expressive:** nicht übernommen — Yuno/Glass bleibt.

### Chat-UI (weiter gültig)

1. **Immer Karten** / Composer schwebt / Status-Scrim / Raumname / Jump über Mic / Plus-Scrim full-screen.
2. **Emoji-Picker (X-Sheet):** Solid floating Overlay, Slide-up, Drag-Handle, Swipe-dismiss.
3. **Emoji-Kategorien:** `ScrollableTabRow`, Icons **24 dp**.
4. **Emoji-Suche:** Runde Pill; bleibt **im** Sheet.
5. **IME:** `imePadding` nur wenn Emoji-Picker zu.
6. **Edge-to-edge unten:** kein Layout-`navigationBarsPadding` auf dem Chat-Root; Composer padded.

### Crash-Fix (weiter gültig)

`layerBackdrop` **nur** auf der Timeline; Glass-Chrome außerhalb. Sonst Feedback-Schleife → stiller Crash beim Raum öffnen.

### Invariante (Glas + Backdrop)

Glass-Controls dürfen **nie** im gleichen `layerBackdrop`-Subtree liegen, den sie samplen. Record = Timeline/Liste; Sample = Chrome (Top-Chips, Composer, Menüs).

### Was die App jetzt ist

Fork von Element X Android, sichtbar **Aether X**, installierbar neben Element X. Kotlin-Pakete bleiben `io.element.android.*`. Nur die `applicationId` ist `de.aether.x`. Debug-APK `de.aether.x.debug` war 2026-11-26 auf dem Gerät; Raum-Profil öffnet nach Molecule-Picker-Fix ohne Crash.

### Phasen, die schon im Code liegen

1. **Name und Installations-ID.** Launcher, User-Agent, Passwort-Gerätename und die meisten UI-Sätze heißen Aether X. `applicationId` ist `de.aether.x` (Debug `.debug`, Nightly `.nightly`). `namespace` des App-Moduls bleibt `io.element.android.x`.
2. **Session-Verifizierung nur per Recovery Key.** Nach dem Login öffnet sich direkt die Key-Eingabe. Erfolg erst, wenn der Status `Verified` ist (Timeout 20 s). „Use another device“ startet dieser Flow nicht mehr. SAS mit einer anderen Person, eingehende Verifizierung und QR-Login bleiben.
3. **Login auf matrix.org.** OAuth-Redirect ist `io.element.aether:/` (Debug `io.element.aether.debug:/`). `applicationId` bleibt `de.aether.x`. Ein schon installiertes APK mit dem alten Schema `de.aether.x.debug` muss neu gebaut werden.
4. **Debug-APK nur arm64-v8a.** Release und Nightly behalten alle ABIs. Es wurde keine APK erzeugt.
5. **Branding in Settings und About.** Fußzeile nur noch der App-Name. Analytics und Labs sind aus der Liste. About ohne element.io-Rechtstexte, Lizenzen bleiben.
6. **Home-Leiste im Yuno-Look, dann echte Backdrop-Linse.** Tabs nur Chats und Spaces. Plus ist ein Glaskreis, kein grüner FAB. Liquid Glass Home ist eine eigene Einstellung, Standard aus.
7. **Settings-Root neu (Yuno-Chrome).** Floating inset cards, große Seitenüberschrift, zwei getrennte Liquid-Glass-Schalter (Home / Settings). Presenter/Node-Struktur unverändert.
8. **Plus-Button-Glasmenü.** Auf Chats: Plus zeigt Press-Effekt und ein Overlay-Menü mit denselben vier Aktionen wie zuvor im Vollbild-Start-Chat. Kein Vollbild mehr beim Plus. Spaces-Plus bleibt Create Space.
9. **Settings-Top-Bar:** Oben plain, beim Scrollen Glas-Kapsel (siehe unten).
10. **Plus-Menü ohne Regenbogen-Ränder.** `yunoMenuLiquid` / `yunoMenuFrost` nur Blur + Tint.
11. **Phase 5 — Chat-Glass.** Top-Chips (Back, Raumname, Voice, Video), Composer-Glas, Anhang-Glasmenü, eigener Schalter „Liquid Glass (Chats)“. Untere Home-Navigation bleibt im Chat ausgeblendet.
12. **Phase 6 — Chatdesign & Raum-Profil.** Room-Profil-Sheet, per-room Theme, RoomDetails floating cards, Emoji-Handle.

### Was schon funktioniert (im Code, nicht auf dem Gerät geprüft)

- Parallelinstallation über die andere `applicationId`.
- Recovery-Key-Flow ohne Sprung auf ein anderes Gerät. Presenter- und View-Tests dazu sind grün.
- Redirect-Schema, das die matrix.org-Policy für `element.io` akzeptiert. Der echte Login wurde nicht ausgeführt.
- **Vier** Settings-Schalter: Home (`liquidGlass`), Settings (`settingsLiquidGlass`), Chats (`chatsLiquidGlass`), Room profiles (`roomProfilesLiquidGlass`) — jeweils Default `false`, unabhängig.
- Home-Leiste nur auf dem Home-Scaffold. Chat hat sie nicht.
- Settings-Root mit floating cards; Top-Bar plain→Glas beim Scrollen.
- Plus-Menü Home: Overlay mit Backdrop-Blur.
- **Chat-Top-Bar:** Overlay über der Timeline (Nachrichten laufen unter den Chips). Unten (neueste Nachrichten, `firstVisibleItemIndex==0`) plain; beim Hochscrollen (ältere) Glas-Chips mit Alpha+Scale wie Settings (~56 dp, FastOutSlowIn). Voice-Call-Icon auch in Gruppenräumen.
- **Chat-Composer:** Textfeld, Plus, Voice-Recording/Preview nutzen `yunoLiquidBar`/`yunoBlurredBar` wenn API≥31 (gesteuert von `LocalLiquidGlassEnabled` = Chats-Schalter).
- **Chat-Anhang-Menü:** `AetherAttachmentsMenu` — in-window Glas-Overlay (Scale+Fade wie Home-Plus-Menü), kein ModalBottomSheet.
- **Chatdesign:** Katalog in `chatdesign/ChatDesignTheme.kt` (`bubbleColor` + `otherBubbleColor`); Prefs `RoomChatDesignStore`; Picker im Raum-Profil; Backdrop in `MessagesViewContent`; Bubbles via `LocalChatDesign` + Luminanz-Textfarben.
- **Chat unten:** Canvas-Hintergrund edge-to-edge; Composer trägt Nav-Insets.
- **Raum-Profil Chrome:** Overlay-Chips, Scaffold ohne topBar-Surface.
- Compile visuelle Fixes: designsystem / messages:impl / roomdetails:impl SUCCESS.

### Chat-Top-Bar Scroll-Übergang (Detail — nicht ändern ohne Absicht)

Timeline: `reverseLayout = true` → Index 0 = unten (live). `chromeProgress` in `MessagesView`:

```
raw = if (firstVisibleItemIndex <= 0) (firstVisibleItemScrollOffset / 56.dp) else 1f
chromeProgress = FastOutSlowInEasing.transform(raw.coerceIn(0f, 1f))
```

`AetherChatGlassChip(liquid)`: **immer** Glas (kein Scroll-Übergang). Top-Bar-Overlay (`zIndex(2)`). `LocalAppBackdrop`/`LocalLiquidGlassEnabled` umschließen den Chat; **`layerBackdrop` nur Timeline**. Composer: `sheetOverlaysContent`. Anhang-Menü: an Plus-Bounds verankert.

### Was noch offen ist

- Chat/Edit/Designs 2026-11-27 umgesetzt (Compile grün). Gerätetest der neuen Punkte noch offen (Custom Change/Remove, Overlay-Sheet, Scroll-Hide, 30 Designs).
- Chat-Unterdetails (Thread-Top-Bar, Selection-Top-Bar) noch Element-X-Standard.
- Unterseiten der Settings (Notifications, Media, …) weiter Element-X-`PreferencePage`.
- Kein Gerätetest: Login, Recovery Key, Leiste, Settings, Plus-Menü, Light/Dark, Scroll.
- Keine APK in diesen Sessions gebaut. Erwarteter Debug-Pfad: `app/build/outputs/apk/gplay/debug/app-gplay-arm64-v8a-debug.apk`. Launcher „Aether X dbg“, Id `de.aether.x.debug`.
- Push: `PUSHER_APP_ID` ist weiter `im.vector.app.android`. `google-services` ist im App-Modul auskommentiert. Firebase für `de.aether.x` fehlt.
- Deep Links `element:` und element.io bleiben registriert. Android kann einen Chooser mit Element X zeigen.
- Fastlane außer en-US sagt weiter Element X. Manche Preview-Fixtures auch.
- Screenshot-Baselines nicht neu aufnehmen. CI-Label `Record-Screenshots` erst, wenn ein PR die Previews wirklich ändern soll.
- Yuno-Teile, die nicht übernommen sind: Haze als Bibliothek, Mini-Player, Shared Element Transition, Leiste beim Scrollen ein- und ausklappen, voller `IosMenuPopover`-Animationsstack.

### Dateien, an denen die Leiste hängt

Alle Pfade relativ zum Projektroot.

Home, Leiste und Plus:

- `features/home/impl/src/main/kotlin/io/element/android/features/home/impl/AetherFloatingTabBar.kt` — Kapsel, Tabs, Plus (Press: Scale 0.86 + `translationY`, `GlassSpring`), meldet Plus-Bounds per `onPlusBoundsInWindow`. Preview `AetherFloatingTabBarPreview`.
- `libraries/aetherglass/.../glass/AetherLiquidGlass.kt` — `yunoLiquidBar` / `yunoBlurredBar` / `yunoMenuLiquid` / `yunoMenuFrost` / `LocalAppBackdrop`. Menu ohne Lens/Chroma (Regenbogen-Fix); Bar behält Linse bei Liquid an.
- `libraries/aetherglass/.../backdrop/` — Kyant0/backdrop v2.0.0 (früher unter home).
- `features/home/impl/src/main/kotlin/io/element/android/features/home/impl/AetherStartChatMenu.kt` — **kein Popup** (zweites Window bricht Backdrop). Overlay im Home-Window, Panel über Plus-Bounds, Scale+Fade (`placeWithLayer`). Liquid → `yunoMenuLiquid`, aus → `yunoMenuFrost`; äußerer 0.5-dp-Rim am Panel.
- `features/home/impl/src/main/kotlin/io/element/android/features/home/impl/HomeView.kt` — Overlay neben dem Scaffold im gleichen `CompositionLocalProvider`. Plus auf Chats toggelt das Menü; Spaces bleibt Create Space.
- `features/home/api/.../HomeEntryPoint.kt` — Callbacks: `navigateToNewRoom`, `navigateToRoomDirectory`, `navigateToJoinByAddress` (zusätzlich zu `navigateToCreateRoom`).
- `features/startchat/api/.../StartChatEntryPoint.kt` — `InitialTarget` (`Root` / `NewRoom` / `JoinByAddress`) + `Params`. `LoggedInFlowNode.NavTarget.CreateRoom` trägt das Target.
- `features/home/impl/src/main/kotlin/io/element/android/features/home/impl/HomeNavigationBarItem.kt` — nur `Chats` und `Spaces`. Keine weiteren Tabs anlegen, solange das nicht ausdrücklich gewünscht ist. Einstellungen bleiben am Avatar in der Home-Top-Bar.
- `features/home/impl/src/main/kotlin/io/element/android/features/home/impl/HomePresenter.kt` — liest `isLiquidGlassEnabledFlow` in `HomeState.liquidGlassEnabled`.
- `features/home/impl/src/main/kotlin/io/element/android/features/home/impl/HomeState.kt`

Glas und Linse:

- `libraries/aetherglass/` — shared: `LocalAppBackdrop`, `LocalLiquidGlassEnabled`, `liquidGlass`, `yunoLiquidBar`, `yunoBlurredBar`, Menu-Glas, Kyant `backdrop/`. Ab API 31 Blur, ab API 33 Linse. Auflösung 0.33. Home und Preferences nutzen dasselbe Modul.
- `features/home/impl/.../glass/GlassSelectionPill.kt` — `GlassPillMotion`, `GlassSelectionPill`, `FlatSelectionPill` (bleibt in home).

Einstellung (zwei Schalter):

- `libraries/aetherglass/` — shared Kyant backdrop + `yunoLiquidBar` / `yunoBlurredBar` / Menu-Glas / `LocalAppBackdrop` / `LocalLiquidGlassEnabled`. Home und Preferences hängen beide daran.
- `features/preferences/impl/.../root/AetherSettingsChrome.kt` — `AetherSettingsPage` recordet Scroll-Content als `LayerBackdrop`, Capsule ruft `yunoLiquidBar` bzw. `yunoBlurredBar` (identisch zur FloatingTabBar).
- `features/preferences/impl/.../root/PreferencesRootView.kt` — zwei `PreferenceSwitch` in `AppSettingsSection`; übergibt `settingsLiquidGlassEnabled` an die Page.
- `PreferencesRootPresenter.kt` — Events `SetLiquidGlass` / `SetSettingsLiquidGlass`.
- `PreferencesRootState.kt` — `liquidGlassEnabled` + `settingsLiquidGlassEnabled`; Preview-Helper `aPreferencesRootState` ebenfalls.
- `PreferencesRootEvent.kt` — beide Events.
- `AppPreferencesStore` / `DefaultAppPreferencesStore` / `InMemoryAppPreferencesStore` — Keys `liquidGlass` und `settingsLiquidGlass`, Defaults `false`.
- Strings EN `temporary.xml`: `screen_settings_liquid_glass` (+ `_description`), `screen_settings_liquid_glass_settings` (+ `_description`). DE in `values-de/aether_overrides.xml`. `localazy.xml` nicht anfassen.

### Chat-Glass-Dateien (Phase 5)

- `features/messages/impl/.../MessagesView.kt` — `chromeProgress`, Overlay-Top-Bar, `AetherAttachmentsMenu`; **`layerBackdrop` nur Timeline** (Crash-Fix 2026-11-25).
- `features/messages/impl/.../topbars/MessagesViewTopBar.kt` — Glas-Chips Back / Titel / Voice / Video / Threads (Voice auch Gruppen).
- `features/messages/impl/.../glass/AetherChatGlass.kt` — `AetherChatGlassChip` (Settings-Übergang 1:1; Glas nur wenn `isGlassSupported()`).
- `features/messages/impl/.../timeline/components/CallMenuItem.kt` — Voice auch in Nicht-DMs (StandBy).
- `features/messages/impl/.../messagecomposer/AetherAttachmentsMenu.kt` — Glas-Overlay-Anhangmenü.
- `features/messages/impl/.../MessagesPresenter.kt` / `MessagesState` — `chatsLiquidGlassEnabled`.
- `libraries/textcomposer/.../TextComposer.kt` — Glas-Textfeld + Plus-Kreis.
- `libraries/textcomposer/.../VoiceMessageRecording.kt` / `VoiceMessagePreview.kt` — Glas-Oberflächen.
- Prefs: Key `chatsLiquidGlass`; Strings `screen_settings_liquid_glass_chats` (+ `_description`).

### Settings-Redesign (umgesetzt 2026-11-24, Top-Bar nachgezogen)

Layout ersetzt, Verträge nicht. `PreferencesRootNode` / Presenter / Events bleiben. Unterseiten weiter über die bestehenden Entry Points.

- `features/preferences/impl/.../root/AetherSettingsChrome.kt` — Yuno-Chrome: `AetherSettingsPage` mit **schwebender Frost-Kapsel** (Inset 12 dp, Ecken 20 dp, Schatten 6→10 dp, Haarstrich, Fill 0.78→0.92 beim Scrollen; keine echte Backdrop-Linse — Dep-Zyklus home↔preferences). `AetherSettingsPageTitle`, `AetherSettingsGroup`, `AetherSettingsRowDivider`.
- `features/preferences/impl/.../root/PreferencesRootView.kt` — nutzt `AetherSettingsPage` statt `PreferencePage`.
- `features/preferences/impl/.../account/PreferencesAccountView.kt` — dieselben floating groups (Account, Security/Notifications, Moderation, Sign-out).
- Presenter/Node unverändert. About und VersionFormatter wie zuvor (Aether X).
- Unterseiten (Notifications, Media, …) sind noch das Element-X-`PreferencePage`. Nur der Root hat die Frost-Top-Bar.

### Identität, Login, Verifizierung (Kurzpfade)

- `plugins/src/main/kotlin/config/BuildTimeConfig.kt` — `APPLICATION_ID`, `APPLICATION_NAME`, `METADATA_HOST_REVERSED`.
- `app/build.gradle.kts` — Debug-Suffix, arm64-Filter, `app_name`, `login_redirect_scheme`.
- `appconfig/src/main/kotlin/io/element/android/appconfig/ApplicationConfig.kt` — `PRODUCTION_APPLICATION_NAME`, `DESKTOP_APPLICATION_NAME` bleibt `Element`.
- `features/ftue/impl/src/main/kotlin/io/element/android/features/ftue/impl/sessionverification/FtueSessionVerificationFlowNode.kt`.
- `features/securebackup/impl/` — Recovery-Key-Presenter und View.
- Marken-Overrides: `app/src/main/res/values*/aether_overrides.xml` (40 Locales, nicht jeder Key in jeder Datei).

### Performance, Scroll und Debug-Build

Beobachtung vom 18. November 2026: Beim Scrollen durch die Chats wirkt die App nicht so flüssig. Vermutung war der Debug-Build. Beides kann zusammenkommen. Es ist nicht gemessen.

Debug-Build:

- `debug` in `app/build.gradle.kts` ist der übliche debuggable Build ohne Release-Optimierung. ART und Compose lassen dabei Prüfungen und langsamere Pfade an. Ein Vergleich mit Element X aus dem Play Store (Release, R8) ist kein Vergleich derselben Bauart. Ein lokaler Release- oder Benchmark-Build derselben Revision ist der faire Test.
- Debug packt nur `arm64-v8a`. Das macht die APK kleiner, nicht die Laufzeit schneller.

Home-Liste, zusätzlich zum Debug-Build:

- Solange der Home-Screen offen ist und das Gerät Android 12 oder neuer ist, nimmt `HomeView` die Liste in einen `layerBackdrop` auf. Das gilt bei Liquid Glass an und aus. Der Schalter entfernt die Aufnahme nicht. Die Leiste zeichnet daraus den Blur, bei Liquid Glass an zusätzlich die Linse.
- `GlassPillMotion` rechnet nur, während die Pille fährt, und nur bei Liquid Glass an.
- Das Huawei P40 Lite E (Android 10) zeichnet diese Aufnahme nicht. Galaxy A54 und A17 schon.
- Ruckeln in der Raumliste auf einem neuen Gerät kann also vom Debug-Build und von dieser Aufnahme kommen. Zum Trennen: dieselbe Revision als Release bauen, und in einem zweiten Versuch `layerBackdrop` in `HomeView` kurz abschalten. Den Schalter allein auszumachen lässt den Blur weiterlaufen.

Geöffneter Chat:

- Home-Leiste fehlt im Chat. Ab Phase 5 recordet `MessagesView` die **Timeline** als `layerBackdrop` (Chrome außerhalb). Ruckeln in der Nachrichtenliste kann von Debug-Build und dieser Aufnahme kommen — nicht von der Home-Linse.

### Build, ohne eine APK zu erzeugen, solange niemand danach fragt

- Kompilieren der Leiste: `.\gradlew.bat :features:home:impl:compileDebugKotlin --offline`
- Debug-APK, wenn ausdrücklich gewünscht: `.\gradlew.bat :app:assembleGplayDebug`. Nur arm64. Gradle-Cache nicht umziehen. Wenn neu geladen werden muss: `GRADLE_USER_HOME=G:\0_Dependencies\Android\gradle`.
- Tests, die schon grün waren: Recovery-Key-Presenter und -View, Chooser-View, About, VersionFormatter, Preferences-Root. Nach der Linse ist nur `compileDebugKotlin` des Home-Moduls noch einmal gelaufen, nicht die Presenter-Tests.

## Identität der App

| | Wert |
| :--- | :--- |
| Produktname | Aether X |
| `applicationId` Release | `de.aether.x` |
| Debug | `de.aether.x.debug` (Suffix in `app/build.gradle.kts`) |
| Nightly | `de.aether.x.nightly` |
| `namespace` des App-Moduls | bleibt `io.element.android.x` |
| Kotlin-Pakete | bleiben `io.element.android.*` |
| OAuth-Redirect-Scheme | `io.element.aether` / `io.element.aether.debug` / `io.element.aether.nightly`, URL-Form `io.element.aether:/` |
| Launcher-Name | `Aether X`, Debug `Aether X dbg`, Nightly `Aether X nightly` |
| Passwort-Login Gerätename | `Aether X Android` |
| User-Agent | beginnt mit dem Launcher-Namen aus `BuildMeta.applicationName`, also `Aether X/...` bzw. `Aether X dbg/...` |
| OAuth `clientName` | derselbe `applicationName` (`OAuthConfigurationProvider`) |

Element X bleibt `io.element.android.x`. Beide Apps können nebeneinander installiert werden, weil die Installations-ID die `applicationId` ist. FileProvider und Startup-Provider nutzen `${applicationId}` und kollidieren nicht.

`libraries/core/.../BuildMeta.kt` `isElement()` prüft weiter die offiziellen Element-IDs. Aether X ist damit kein Element-Build. Einziger Aufrufer: Posthog-Endpoint in `PosthogEndpointConfigProvider`. FOSS-Build hat keinen Posthog-Key. Nicht auf `de.aether.x` umbiegen.

## Geänderte Dateien (dieser Schritt)

- `plugins/src/main/kotlin/config/BuildTimeConfig.kt`
  - `APPLICATION_ID = "de.aether.x"`
  - `APPLICATION_NAME = "Aether X"`
  - `METADATA_HOST_REVERSED` war zuerst `de.aether.x`, das matrix.org ablehnt. Seit dem Login-Fix `io.element.aether` (siehe unten). Vor dem Fork war der Wert `null`, Fallback `io.element.android`.
- `appconfig/src/main/kotlin/io/element/android/appconfig/ApplicationConfig.kt`
  - `PRODUCTION_APPLICATION_NAME = "Aether X"` (vorher `"Element"`). Das füllt Platzhalter wie den Willkommenstext „Welcome to the fastest %1$s ever.“
  - `APPLICATION_NAME` bleibt leer, damit der Launcher-Name aus `R.string.app_name` kommt. `app_name` setzt `app/build.gradle.kts` per `resValue` aus `BuildTimeConfig.APPLICATION_NAME`.
  - `DESKTOP_APPLICATION_NAME` bleibt `"Element"`. Siehe Verifizierung.
- `libraries/matrix/impl/.../auth/RustMatrixAuthenticationService.kt` — `initialDeviceName = "Aether X Android"` nur im Passwort-Login.
- `app/src/main/kotlin/io/element/android/x/info/Logs.kt` — Log-Zeile heißt „Aether X“, URL zeigt weiter auf den Upstream-Commit von element-x-android.
- `features/login/.../classic/ElementClassicConnection.kt` — Fehlertext „not compatible with Aether X“. Element Classic als andere App bleibt Element Classic.
- `features/rageshake/.../crash/VectorUncaughtExceptionHandler.kt` — Crash-Log-Präfix `Aether X`. Der Crash-Dialog selbst nimmt `buildMeta.applicationName` (`DefaultCrashDetectionPresenter`) und folgt damit dem Launcher-Namen.
- `app/src/main/res/values*/aether_overrides.xml` — 40 Locales. Überschreibt nur:
  - `screen_onboarding_welcome_title` → überall `Aether X` (vorher „Be in your element“ / „Sei in deinem Element“)
  - `screen_room_timeline_legacy_call` — „Element X“ durch „Aether X“ in der bestehenden Übersetzung
  - `screen_notification_settings_sound_element_default` / `_fade` — Marke „Element“ durch „Aether“ (de: „Aether-Standard“, „Aether Fade“)
- `fastlane/metadata/android/en-US/title.txt` → `Aether X - Secure Chat & Call`
- `fastlane/metadata/android/en-US/full_description.txt` — Produktname auf Aether X. Element Classic und `app.element.io` bleiben, weil das andere Produkte / die Web-Adresse sind.
- `project_memory.md` — diese Datei, neu.

## Bewusst nicht geändert

- Kotlin-`package` und `namespace` aller Module. `shortcuts.xml` `targetClass` bleibt `io.element.android.x.MainActivity` (das ist die Klasse, nicht die Installations-ID).
- `PUSHER_APP_ID` bleibt der Upstream-Default `im.vector.app.android` (`libraries/push/impl/build.gradle.kts`), solange `BuildTimeConfig.PUSHER_APP_ID_*` null ist. Ein anderer Pusher-App-Id kann am Push-Gateway von matrix.org hängen bleiben. FCM hängt zusätzlich an `google-services.json` und der Paket-ID. Das Google-Services-Plugin in `app/build.gradle.kts` ist auskommentiert. Push über Firebase für `de.aether.x` braucht ein eigenes Firebase-Projekt. UnifiedPush ist davon getrennt.
- Deep Links im Manifest bleiben: `matrix:`, `element:` (host `user`/`room`), `https://app.element.io`, `develop.element.io`, `staging.element.io`, `https://mobile.element.io` + Pfad `/element/` (`ELEMENT_LINKS_ENABLED` bleibt `true`). Android kann bei diesen Links einen Chooser zwischen Element X und Aether X zeigen. `assetlinks.json` von element.io listet `de.aether.x` nicht, verifizierte App-Links bleiben bei Element, wenn dessen Signatur passt.
- „Element Call“, „Element Pro“, „Element Classic“ in Strings und Code. Das sind andere Produkte. `element_call` in `features/call/impl/.../do_not_translate.xml` bleibt. Notification-Channels heißen nicht „Element“ (Call, Noisy, Silent, …) und wurden nicht angefasst.
- Preview-Fixtures (`"Element X"` in `*PreviewParam.kt`, `QrCodeErrorView`-Preview). Die laufen nicht in der installierten App. Ändern würde Screenshot-Baselines verschieben. CI zeichnet Screenshots, lokal nicht aufnehmen.
- Fastlane-Metadaten außer `en-US`.
- `CHANGES.md`, `README.md`, `AGENTS.md`.
- Settings-UI, Tab-Bar, Verifizierungsflow, Feature-Flags, Sync, E2EE, Medien, Calls, Threads, Spaces.
- Copyright-Header der Upstream-Dateien.

## Wo der Name herkommt

Fast alle UI-Texte sagen nicht „Element“ als festes Wort. Sie bekommen den Namen zur Laufzeit:

- Launcher, Manifest-Label, System-Benachrichtigungsname: `R.string.app_name` aus `BuildTimeConfig.APPLICATION_NAME`.
- Viele Sätze: `BuildMeta.applicationName` (gleicher Wert, außer `ApplicationConfig.APPLICATION_NAME` ist gesetzt — ist es nicht).
- Onboarding-Satz und ein paar Login-Stellen: `BuildMeta.productionApplicationName` = `Aether X`.
- QR-/Desktop-Copy: `BuildMeta.desktopApplicationName` = weiterhin `Element`.
- Analytics-Opt-in: `buildMeta.applicationName`.
- Version in den Settings: `settings_version_number` = „Version: %1$s (%2$s)“ ohne Produktnamen. Der Screen-Titel ist `common_settings`.
- About (`AboutPresenter`) zeigt Legal-Links, keinen Produktnamen. Die Links zeigen weiter auf element.io (`URL_COPYRIGHT`, `URL_ACCEPTABLE_USE`, `URL_PRIVACY` in `BuildTimeConfig` sind null, Defaults in `features/preferences/impl/build.gradle.kts`).

Enterprise-Builds ersetzen `productionApplicationName` und `desktopApplicationName` durch den Launcher-Namen (`AppBindingContainer`, `isEnterprise`). FOSS ist der normale Pfad.

## Verifizierung — umgesetzt 2026-11-17

Nach dem Login ist der einzige eigene Weg der Recovery Key. „Mit anderem Gerät verifizieren“ wird nicht mehr gestartet und der Button ist aus der Auswahl entfernt.

Ablauf:

1. `FtueSessionVerificationFlowNode` startet direkt mit `SecureBackupEntryPoint.InitialTarget.EnterRecoveryKey`. Der alte Chooser (`ChooseSelfVerificationMode`) und `NavTarget.UseAnotherDevice` sind aus diesem Flow entfernt.
2. `SecureBackupEnterRecoveryKeyPresenter` ruft `encryptionService.recover(recoveryKey)` auf (`recoverAndFixBackup` im Rust-SDK).
3. Danach `SessionVerificationService.refreshVerificationStatus()`. Der Verification-Listener feuert bei Recovery oft nicht. Zusätzlich liest `RustSessionVerificationService` den Status neu, sobald der Recovery-State `ENABLED` wird.
4. Erfolg erst, wenn `sessionVerifiedStatus` innerhalb von 20 Sekunden `Verified` ist. Sonst `RecoveryDidNotVerifyException`. Der Key steht nicht in der Exception und wird nicht geloggt.
5. Erfolg zeigt den Dialog „Recovery key confirmed“ / „This device is now verified…“. Erst OK ruft `onDone` auf. Fehler zeigen den bestehenden Dialog „Incorrect recovery key“, bzw. den neuen Text, wenn der Key akzeptiert wurde, das Gerät aber nicht verifiziert ist.
6. `SecureBackupEntryPoint.Callback.onDone` im FTUE ruft direkt `callback.onDone()` auf. Kein `backstack.newRoot(UseAnotherDevice)` mehr.
7. „Lost your recovery key?“ öffnet `ResetIdentity` innerhalb von `SecureBackupFlowNode`. Dort bleibt Abmelden, wenn Reset der einzige Weg ist.

Bewusst behalten:

- Eingehende SAS-Anfragen und die Verifizierung einer anderen Person (`VerificationRequest.Outgoing.User`, `IncomingVerification*`). Das ist E2EE, nicht die Selbst-Verifizierung über ein zweites Gerät.
- QR-Login und „Link new device“. Das ist ein Anmeldeweg, kein „Use another device“-Button.
- `DESKTOP_APPLICATION_NAME` bleibt `"Element"`, weil der QR-Text den Desktop-Client meint.
- Der Chooser-Screen existiert noch im Modul, wird vom Login aber nicht mehr geöffnet. Sein Button „Use another device“ ist entfernt. `canUseAnotherDevice` ist im Presenter immer `false`.

Neue Strings, Englisch in `features/securebackup/impl/src/main/res/values/temporary.xml`, Deutsch in `values-de/aether_overrides.xml`:

- `screen_recovery_key_confirm_success_content`
- `screen_recovery_key_confirm_not_verified`

Titel des Erfolgsdialogs ist der vorhandene String `screen_recovery_key_confirm_success`.

Getestet, beide `testDebugUnitTest` grün:

- `SecureBackupEnterRecoveryKeyPresenterTest` (Erfolg nur wenn der Status danach `Verified` ist, sonst `RecoveryDidNotVerifyException`)
- `SecureBackupEnterRecoveryKeyViewTest` (Erfolgsdialog, dann OK; „Lost your recovery key?“)
- `ChooseSessionVerificationModePresenterTest` / `ViewTest` (anderes Gerät nie angeboten, Button nicht im Baum)
- `DefaultSessionVerificationEntryPointTest`
- Zusätzlich `:libraries:matrix:impl:compileDebugKotlin` grün

Nicht auf einem Gerät geprüft: echter Login, Homeserver, ob `recoverAndFixBackup` die Session wirklich auf `Verified` setzt. Wenn das SDK den Status nicht dreht, sieht der Nutzer nach 20 Sekunden den Fehler und landet nicht im Chat mit einer unbestätigten Session.

## Verifizierung — erste Hinweise (Historie, vor dem Umbau)

Ziel war: Nach dem Login nur noch den Recovery Key. Den Weg „mit anderem Gerät verifizieren“ ausblenden. Login + Recovery Key muss direkt durchlaufen. Nutzer-zu-Nutzer-Verifizierung (SAS/Emojis mit einer anderen Person) ist E2EE-Kern und bleibt. QR-Login („Sign in with QR code“) ist ein Anmeldeweg, nicht der Button „Use another device“.

Relevanter Flow, First-Time-User-Experience:

- `features/ftue/impl/.../sessionverification/FtueSessionVerificationFlowNode.kt`
  - `NavTarget.Root` → Auswahl.
  - `NavTarget.UseAnotherDevice` → `OutgoingVerificationEntryPoint` mit `VerificationRequest.Outgoing.CurrentSession`.
  - `NavTarget.EnterRecoveryKey` → `SecureBackupEntryPoint.InitialTarget.EnterRecoveryKey`.
  - `NavTarget.ResetIdentity` → Key zurücksetzen.
- `features/ftue/impl/.../choosemode/ChooseSelfVerificationModeView.kt`
  - Button `screen_identity_use_another_device` („Use another device“), nur aktiv wenn `buttonsState.canUseAnotherDevice`.
  - Button `screen_identity_confirmation_use_recovery_key`.
  - „Can't confirm?“ setzt den Key zurück.
- Strings liegen doppelt in `features/ftue/impl/.../values/localazy.xml` und `features/verifysession/impl/.../values/localazy.xml` (`screen_identity_confirmation_use_another_device`, `screen_session_verification_use_another_device_title` = „Open the app on another verified device“).

Der alte Haken ist behoben. `SecureBackupEntryPoint.Callback.onDone` in `FtueSessionVerificationFlowNode` hat nach erfolgreichem Recovery Key `backstack.newRoot(NavTarget.UseAnotherDevice)` gemacht. Das ist entfernt. Nach gültigem Key und bestätigtem `Verified` geht der Flow über den Erfolgsdialog zu `callback.onDone()`.

Outgoing-Verifizierung der eigenen Session: `features/verifysession/impl/.../outgoing/` (`OutgoingVerificationView` nimmt für `CurrentSession` die Texte `screen_session_verification_use_another_device_*`). Eingehende Anfragen einer anderen Person: `incoming/`. Die nicht entfernen.

`DESKTOP_APPLICATION_NAME` bleibt „Element“, weil der QR-andere-Gerät-Text den Desktop-Client meint. Erst umbenennen, wenn dieser Flow weg ist. Sonst stünde dort fälschlich „Aether X“ für Element auf einem anderen Gerät.

Tests, die der spätere Umbau trifft: `ChooseSessionVerificationModeViewTest`, `ChooseSessionVerificationModePresenterTest`, Outgoing-Verification-Presenter-Tests (Recovery-Key-Abschluss ist dort schon ein Testfall).

## Design — erste Hinweise (nicht umgesetzt)

Yuno-Quellen, Stand master, nicht ins Repo kopiert:

- https://github.com/danielkanan/Yuno/blob/master/app/src/main/java/com/yuno/floatingtabbar/FloatingTabBar.kt
- https://github.com/danielkanan/Yuno/blob/master/app/src/main/java/com/yuno/floatingtabbar/GlassSelectionPill.kt

`FloatingTabBar` ist die vendored Library „compose-floating-tab-bar“ v1.0.1 (Elyes Mansour, Apache-2.0), in Yuno lokal geändert: kein ConstraintLayout, zentrierte Pille, `tabBarContentModifier` als Factory, weil ein gemeinsamer Liquid-Glass-Modifier den Shape-Cache pro Frame kaputt macht. Die Bar kann inline/expanded und hängt an einem `NestedScrollConnection`. Glas hängt an `LocalLiquidGlassEnabled`, Backdrop und `isGlassSupported`.

`GlassSelectionPill` ist eine eigene Physik (`GlassPillMotion`): Feder für die Fahrt, Lift über die Bar, Squash aus der Beschleunigung, Glas nur während der Bewegung, am Ende wieder eine flache Pille (`FlatSelectionPill`). Die Linse (`lens`, chromatische Aberration) läuft nur ab API 33 (`TIRAMISU`). Pro Frame `withFrameNanos`. Das ist teuer, wenn es immer an ist.

Ist-Zustand zum Zeitpunkt dieser Notiz (überholt): Die Home-Leiste war damals noch `HorizontalFloatingToolbar` in `HomeView.HomeBottomBar`. Der gültige Stand steht unter „Untere Navigation, Yuno-Stil“ weiter unten. Tabs bleiben Chats und Spaces.

Geplanter späterer Schnitt, ohne die Home-Logik zu duplizieren:

- Standard: dieselbe Leiste, schwebend, Hintergrund transparent bzw. leichtes Scrim, keine Blur-Linse, keine Frame-Schleife. Performance darf nicht unter Element X fallen. Die vorhandene `HorizontalFloatingToolbar` restylen, nicht den ganzen Yuno-Stack als Default einbauen.
- Optional „Liquid Glass“: Einstellung in den Settings, persistiert in `AppPreferencesStore` (`libraries/preferences/api/.../store/AppPreferencesStore.kt` plus Impl). Default aus. Nur dann die animierte Auswahl-Pille. Auf API &lt; 33 die flache Pille, keine Linse. `reduceMotion` respektieren, analog zu Yunos `rememberReducedMotion`.
- Lizenzheader behalten, falls Quelltext übernommen wird. Nicht die ganze Yuno-App einbinden (Backdrop, Mini-Player, SharedTransition der Accessory). Aether X braucht nur die Tab-Leiste für Chats/Spaces.
- Settings neu: heutiger Screen ist `features/preferences/impl/.../root/PreferencesRootView.kt` (`PreferencePage`, Konto, Kategorien, About, Notifications, Labs, Developer). Der Umbau ersetzt das Layout, nicht die Presenter-Verträge und nicht die Navigation (`PreferencesRootNode` und die bestehenden Entry Points). Neue Option Liquid Glass als eigener Eintrag, erst wenn die Leiste sie liest.
- Screenshot-Tests der Home- und Settings-Previews werden sich ändern. Nicht lokal aufnehmen. CI-Label `Record-Screenshots` erst, wenn der visuelle Umbau wirklich dran ist.

## Performance und Kernfunktionen

In diesem Schritt keine Laufzeitpfade angefasst außer Namens-Strings, der OAuth-Scheme und der Passwort-Geräte-Name. Sync, E2EE, Medien, Calls, Threads, Spaces, Notifications, Lockscreen bleiben im Code wie im Upstream.

## Login matrix.org — OAuth-Redirect (2026-11-17)

Fehler beim Login: `client registration failed … invalid_redirect_uri: invalid redirect_uri`.

Ursache: matrix.org nutzt den Matrix Authentication Service. Dessen Dynamic-Client-Registration-Policy (`client_registration.rego`) akzeptiert ein natives Redirect nur, wenn das Schema das Reverse-DNS der `client_uri` ist. Die `client_uri` ist `https://element.io/apps/android` (`OAUTH_CLIENT_URL_PATH = apps/android`, Host `element.io`). Erlaubt ist damit jedes Schema, das mit `io.element.` beginnt, ohne Host, Form `schema:/`. `io.element.android:/` (Element X) erfüllt das. `de.aether.x:/` nicht. Die Meldung ist genau die Policy-Verletzung `invalid redirect_uri`, kein separates Allowlist-Problem.

Änderung in `plugins/src/main/kotlin/config/BuildTimeConfig.kt`:

- `METADATA_HOST_REVERSED = "io.element.aether"`
- `APPLICATION_ID` bleibt `de.aether.x`. Die Installations-ID und das OAuth-Schema sind unabhängig. Parallelinstallation zu Element X bleibt.
- Debug-Redirect: `io.element.aether.debug:/`
- Release: `io.element.aether:/`
- Nightly: `io.element.aether.nightly:/`
- Gesetzt als `resValue` `login_redirect_scheme` in `app/build.gradle.kts`, gelesen von `DefaultOAuthRedirectUrlProvider` (`scheme + ":/"`), übergeben als `redirectUri` in `OAuthConfigurationProvider`. Das Manifest-Intent-Filter nutzt `@string/login_redirect_scheme`.

Nicht auf `io.element.android` zurückgesetzt. Das würde den Login auch freischalten, aber Element X und Aether X würden denselben Callback beanspruchen. `io.element.aether` besteht dieselbe Reverse-DNS-Prüfung und kollidiert nicht mit `io.element.android` / `.debug` / `.nightly`.

Passwort-Login und SSO auf matrix.org laufen beide über diese Client-Registrierung. Der Fehler kam vor der eigentlichen Anmeldung. Die Session-Speicherung danach ist unverändert (`SessionStore` nach erfolgreichem Login).

Ein neu gebautes APK ist nötig. Ein schon installiertes Debug-APK hat das alte Schema `de.aether.x.debug` fest in den Resources. Nicht gegen einen Homeserver geprüft.

## Debug-APK nur arm64-v8a (2026-11-17)

Lokal reichen Galaxy A17 5G, Galaxy A54 5G und Huawei P40 Lite E. Alle drei sind arm64. In `app/build.gradle.kts`, nur für den Build-Typ `debug`:

- `ndk.abiFilters` ist nur `arm64-v8a`. Damit packt der Debug-Build die nativen Bibliotheken der anderen ABIs nicht ein. Release und Nightly erben weiter die Filter aus `defaultConfig`: `armeabi-v7a`, `x86`, `arm64-v8a`, `x86_64`.
- In `androidComponents.onVariants` werden Debug-Outputs außer `arm64-v8a` abgeschaltet (`output.enabled`). Das betrifft `armeabi-v7a`, `x86`, `x86_64` und die Universal-APK. Ein Debug-App-Bundle hat einen einzelnen Output ohne ABI-Filter (`OutputType.SINGLE`) und bleibt an; die `.so`-Dateien darin sind trotzdem nur arm64, weil `abiFilters` gilt.
- Die Splits in `defaultConfig` sind unverändert. Nightly lädt weiter `app-gplay-universal-nightly.apk` hoch.

`assembleGplayDebug` und `assembleDebug` (gplay und fdroid) erzeugen damit pro Flavor nur die arm64-Debug-APK, typisch `app/build/outputs/apk/gplay/debug/app-gplay-arm64-v8a-debug.apk`. Es wurde keine APK gebaut. `:app:assembleGplayDebug --dry-run` ist durchgelaufen, die Build-Datei wird also konfiguriert. Die Taskliste zeigt weiter eine `packageGplayDebug`-Task; welche Dateien sie schreibt, legt `output.enabled` fest, nicht die Taskanzahl.

Release und Nightly bleiben bei allen vier ABIs plus Universal.

## Branding in Settings und About (2026-11-17)

Sichtbare Element-Bezeichnung in den Einstellungen und im About ist auf Aether X gezogen. Navigation und Chat sind nicht angefasst.

Settings:

- Die Fußzeile kommt aus `DefaultVersionFormatter` und ist nur noch `BuildMeta.applicationName`. Das ist „Aether X“, im Debug „Aether X dbg“, nightly „Aether X nightly“. Der Text „Version: 26.11.1 (…)“ steht dort nicht mehr. Die Versionsnummer im Manifest bleibt `Versions.VERSION_NAME` (`26.11.1`), sie ist die Build-Nummer, nicht mehr die sichtbare Produktbezeichnung.
- Analytics und Labs sind aus `PreferencesRootView` entfernt, auch wenn Provider oder Labs-Flags da wären. Die Screens und die Navigation dazu gibt es noch, sie sind nur nicht mehr in der Liste. Entwickleroptionen bleiben und öffnen sich weiter über mehrfaches Tippen auf die Fußzeile.
- In den Entwicklereinstellungen heißt die Anruf-Kategorie „Calls“, nicht „Element Call“. Die Texte zur Anruf-URL sagen Aether X.

About:

- Titelleiste ist der App-Name aus `BuildMeta.applicationName`.
- Darunter der Satz aus `screen_about_aether_subtitle` („A secure messenger.“, deutsch „Ein sicherer Messenger.“ in `features/preferences/impl/.../values-de/aether_overrides.xml`).
- Copyright, Acceptable Use und Privacy von element.io werden nicht mehr angezeigt. Die Datenklasse `ElementLegal` und die URLs bleiben im Presenter, die View nutzt sie nicht.
- „Open source licenses“ bleibt als einzelner Eintrag, weil die AGPL die Lizenzliste verlangt. Sie ist nicht mehr der Hauptinhalt.

Weitere sichtbare Texte:

- Benachrichtigungston-Vorschau „Element default“ heißt „Aether Default“.
- `element_call` in `do_not_translate.xml` ist „Aether X“.
- Eingehende Anrufe, Bluetooth-Hinweis und die Anruf-URL-Texte sind in den `app/src/main/res/values*/aether_overrides.xml` auf Aether X überschrieben, inklusive der Übersetzungen, die nur „Element“ statt „Element Call“ sagten.
- Element Classic und Element Pro bleiben in den Login-Texten. Das sind andere Apps, kein Name von Aether X.
- `DESKTOP_APPLICATION_NAME` bleibt „Element“ für den QR-Login.

Tests grün: `AboutViewTest`, `AboutPresenterTest`, `VersionFormatterTest`, `PreferencesRootViewTest`.

## Untere Navigation, Yuno-Stil (2026-11-18, zweiter Look)

Die erste Fassung (2026-11-17) war zu blass: `bgCanvasDefault` mit Alpha 0.22, eine fast gleiche Pille, und der Plus-Button war weiter der grüne `FloatingActionButton` (`bgAccentRest`). Die ist ersetzt.

Datei: `features/home/impl/.../AetherFloatingTabBar.kt`. `HomeView.HomeBottomBar` reicht Auswahl, Klick und die Aktion (Chat oder Space anlegen) durch. Der grüne FAB wird dort nicht mehr gebaut.

Bestehende Tabs bleiben **Chats** und **Spaces** (`HomeNavigationBarItem`), jetzt mit Icon und Beschriftung wie Yunos `GlassNavBar` (10 sp, halbfett). Kontakte und Einstellungen sind keine unteren Tabs. Einstellungen bleiben am Avatar in der Home-Top-Bar. Es wurden keine Tabs hinzugefügt oder entfernt. Der Plus-Button sitzt weiter rechts neben der Kapsel, ist aber dieselbe Glasfläche.

Maße, weiter gültig: Kapsel 62 dp, Ecken 50 %, 6 dp Luft über der Systemleiste, Plus als Kreis derselben Fläche, Icon 28 dp, Beschriftung 10 sp. Ungelesen-Zähler bleibt auf Chats. Wischen wechselt den Tab. `ANIMATOR_DURATION_SCALE` 0 setzt die Bewegung auf `snap`. Der frühere Frost ohne Aufnahme (Alpha 0.50 / 0.30, gemalter Schein) ist ersetzt. Der gültige Look steht im Abschnitt „Backdrop“ direkt darunter.

Liquid Glass, Einstellung unverändert:

- Unter App-Einstellungen: „Liquid Glass“, Beschreibung „Animated selection on the floating bar.“ Deutsch in `values-de/aether_overrides.xml`.
- `AppPreferencesStore` (`liquidGlass`, Default `false`): `setLiquidGlassEnabled` / `isLiquidGlassEnabledFlow`. Fake: `InMemoryAppPreferencesStore`.
- `PreferencesRootPresenter` schreibt `SetLiquidGlass`. `HomePresenter` liest den Flow in `HomeState.liquidGlassEnabled`.
- `HomeView` setzt `LocalLiquidGlassEnabled` zusammen mit `LocalAppBackdrop`. Die Leiste liest beide. Default der Einstellung ist `false`.
- Glyph-Farbe bei Liquid Glass: Yunos `glassContentColor` (schwarz auf hell, weiß auf dunkel), ungewählt mit Alpha 0.65. Aus: `iconPrimary` / `iconSecondary`. Das gewählte Icon skaliert auf 1.08. Der Plus-Kreis ist nicht mehr `bgAccentRest`.

Backdrop, seit dem 18. November 2026 im Repo:

- Quelle ist Yunos Kopie von Kyant0/backdrop v2.0.0 (Apache-2.0), plus die Auswahl-Pille aus `GlassSelectionPill.kt` (Bewegung aus liquid_glass_easy, MIT). Liegt unter `features/home/impl/.../backdrop/` und `.../glass/`. Paket `io.element.android.features.home.impl.backdrop` bzw. `.glass`. Jede Datei hat den Element-AGPL-Header und darunter den ursprünglichen Hinweis. Kein AAR, aus demselben Grund wie bei Yuno: fertige Backdrop-AARs sind gegen älteres Compose gebaut und zur Laufzeit gebrochen.
- `HomeView` nimmt die Home-Fläche auf: `rememberLayerBackdrop`, davor die Canvas-Farbe, dann der Inhalt. `Modifier.layerBackdrop` sitzt nur auf der Listen-Box im Scaffold, nicht auf der Leiste, sonst tastet das Glas sich selbst ab. `LocalAppBackdrop` gilt für den ganzen Home-Scaffold. Aufzeichnung nur ab API 31 (`isGlassSupported`). Darunter bleibt eine deckende Füllung mit Haarstrich. Das betrifft das Huawei P40 Lite E (Android 10). Galaxy A54 und A17 können den Blur.
- Auflösung der Effekte ist Yunos `GLASS_RESOLUTION_SCALE` 0.33. Die Aufnahme läuft nur, solange der Home-Screen liegt. Im Chat gibt es diese Leiste und diese Aufnahme nicht.
- Light und Dark sind beide angeschlossen, über `ElementTheme.isLightTheme` und die Helligkeit von `bgCanvasDefault`. Hell: Schleier `#FAFAFA`, Icons schwarz. Dunkel: Schleier `#121212`, Icons weiß. Die Aufnahme selbst ist die Liste im gerade aktiven Theme, also wechselt der Blur mit dem Erscheinungsbild in den Einstellungen mit, nicht nur mit dem System. Auf einem Gerät ist das noch nicht angesehen. Der Tag/Nacht-Preview `AetherFloatingTabBarPreview` enthält beide Stände, ohne aufgezeichnetes Bild.
- Liquid Glass an, ab API 31: `Modifier.liquidGlass` in `AetherLiquidGlass.kt`, 1:1 zu Yuno. Vibrancy, Blur 8 dp, ab API 33 die Linse (Brechung, Tiefe, chromatische Aberration), Highlight, Schatten der Bibliothek, 40-%-Farbstich `#FAFAFA` / `#121212`. Kapsel und Plus-Kreis benutzen denselben Modifier. Die Auswahl-Pille ist `GlassSelectionPill`: die zweite Linse nur während der Fahrt, Physik `GlassPillMotion` mit `withFrameNanos`, und nur solange sie sich bewegt. Liegt sie still, zeichnet `FlatSelectionPill` mit `glassIndicatorColor` (hell Weiß 0.50, dunkel Weiß 0.14).
- Liquid Glass aus, ab API 31: das ist bei Yuno nicht die Linse, sondern Haze-Blur (`HazeMaterials.regular`, Container-Alpha 0.72, `inputScale` 0.33) plus Haarstrich 0.5 dp Weiß 0.10 und Schatten 12 dp. Haze ist nicht als Abhängigkeit im Projekt. Derselbe aufgenommene Backdrop macht den Blur, Radius 20 dp auf 33 % Auflösung, Tönung 0.72, derselbe Rand und Schatten. Die Pille ist dann die flache Akzentfarbe mit Alpha 0.14, wie Yunos `primary` 0.14. Keine Linse, keine Frame-Schleife.
- Weiter nicht übernommen: Haze als Bibliothek, Mini-Player, SharedTransition, Yunos Ein- und Ausklappen der Leiste beim Scrollen.

Prüfung: `:features:home:impl:compileDebugKotlin --offline` ist durch (Exit 0). Kein Gerät, keine APK. Der Blur ist damit kompiliert, nicht auf einem Display gesehen.

Chat:

- Die Leiste hängt nur am Home-`Scaffold` (`FabPosition.Center`). Ein Raum öffnet den Messages-Node darüber. Im Chat gibt es diese Bar nicht.

In diesem Schritt nicht noch einmal angefasst: `HorizontalFloatingToolbar` selbst und das Chat-Layout. Die Einstellung war schon verdrahtet. Der gültige Überblick steht unter „Weiterarbeit“.

Prüfung: `:features:home:impl:compileDebugKotlin --offline` ist durch (Exit 0, etwa 89 s). Kein Screenshot, kein Gerät, keine APK. Die Presenter-Tests dieser Leiste sind in diesem Schritt nicht noch einmal gelaufen. Preview: `AetherFloatingTabBarPreview` (aus und an, auf einem farbigen Verlauf).

## Settings + Plus-Menü (2026-11-24)

Nachzug Glas-Korrektur (Europe/Berlin, Abend):

Ursache Plus-Menü undurchsichtig: Android-`Popup` = zweites Window → `LayerBackdrop`/`positionInWindow`-Sample leer → nur deckende Füllung sichtbar.

Fix:

1. Overlay im Home-Window (neben Scaffold), Plus-Bounds aus der Leiste.
2. `yunoMenuLiquid` / `yunoMenuFrost` sampeln `LocalAppBackdrop` ohne deckende Unterfüllung.
3. Animation skaliert erst das fertig gerenderte Panel (`placeWithLayer`), Frost/Linse bleiben intakt.
4. Settings-Top-Bar: floating Frost-Kapsel (Schatten, Rand, dichter beim Scrollen), bewusst ohne Backdrop-Dep.

Verhalten Plus unverändert funktional (vier Optionen, Press-Spring, über der Leiste).

## Phase 5 Chat-Glass (2026-11-24, Europe/Berlin spät Abend)

Umsetzung:

1. Pref `chatsLiquidGlass` + Settings-Schalter (DE/EN).
2. Top-Bar Overlay + `AetherChatGlassChip` + Scroll-Übergang (Detail oben unter Weiterarbeit).
3. Voice-Call in Gruppen (`CallMenuItem` ohne `isDM`-Gate).
4. Composer/Recording/Preview + Plus → `yunoLiquidBar`/`yunoBlurredBar`.
5. `AetherAttachmentsMenu` statt BottomSheet (Home-Menü-Animation).
6. Compile messages/preferences/textcomposer/aetherglass SUCCESS. Kein Gerätetest.

## Settings-Top-Chrome: plain → Glas beim Scrollen (2026-11-24, Europe/Berlin Abend)

Nutzerwunsch: Oben normaler Text (kein Feld); erst beim Runterscrollen die Glas-Kapsel; flüssiger Übergang.

Umsetzung in `AetherSettingsChrome.kt`:

- `chromeProgress` aus `scrollState` / 56 dp, `FastOutSlowInEasing`.
- Inhalt (Back + Titel) immer plain darüber.
- Glas-Layer (`yunoLiquidBar`/`yunoBlurredBar`) nur bei `progress > 0`, `graphicsLayer` Alpha + Scale 0.94→1.
- Titel-End-Padding lerpt 8→18 dp. Wrap-content, 50%-Pill.
- Compile `:features:preferences:impl:compileDebugKotlin` SUCCESS.

## Settings-Top-Chrome = echte Nav-Bar-Glas-Modifier (2026-11-24, Europe/Berlin Abend)

Nutzerwunsch: 1:1 gleicher Blur/Tint/Rand/Liquid wie FloatingTabBar, nicht nur nachgeahmte Alphas.

Umsetzung:

1. Neues Modul `libraries/aetherglass` — Kyant `backdrop/` + `glass/AetherLiquidGlass.kt` + `LocalLiquidGlassEnabled` aus home herausgezogen. Home und preferences hängen beide daran (kein Zyklus).
2. Home-Imports auf `io.element.android.libraries.aetherglass.*` umgestellt; `GlassSelectionPill` bleibt in home.
3. `AetherSettingsPage`: `rememberLayerBackdrop` auf der Scroll-Column, `CompositionLocalProvider(LocalAppBackdrop, LocalLiquidGlassEnabled=settingsLiquidGlass)`, Capsule mit `yunoLiquidBar` / `yunoBlurredBar` (dieselbe API wie `AetherFloatingTabBar`), wrap-content, 50%-Pill, Höhe 52 dp.
4. Compile `:libraries:aetherglass`, `:features:home:impl`, `:features:preferences:impl` — BUILD SUCCESSFUL.

## Dual Liquid Glass + Settings-Chips + Menü-Rand (2026-11-24, Europe/Berlin Abend)

Nutzerwunsch: (1) Regenbogen am Plus-Menü weg, (2) Settings-Top-Bar als Karten/Chips, (3) zwei getrennte Liquid-Glass-Schalter.

Umsetzung:

1. **Menü-Rand:** In `yunoMenuLiquid` die Linse ganz entfernt (Blur+Tint reicht); Highlight/Shadow/chromaticAberration bleiben aus; interner `GlassEdge`-Border entfernt (äußerer Rim nur noch in `AetherStartChatMenu`). `yunoMenuFrost` ebenso ohne Edge-Border.
2. **Settings-Top-Bar:** `AetherSettingsPage` baut eine `Row` mit zwei `AetherSettingsTopChip`s (Back 44 dp, Titel `weight(1)`). Frost-Alphas Idle/Scrolled × Liquid/Frost × Light/Dark. Dichter beim Scrollen. Kein TopAppBar mehr, kein Home-Backdrop.
3. **Zwei Prefs:** DataStore `liquidGlass` (Home: Bar/Plus/Menü) und `settingsLiquidGlass` (nur Settings-Chrome-Transparenz). API + DefaultStore + InMemory + Presenter/State/Event/View + EN/DE-Strings. Home-Presenter liest weiterhin nur `liquidGlass`.

Compile: `:features:preferences:impl:compileDebugKotlin`, `:features:home:impl:compileDebugKotlin`, `:libraries:preferences:test/impl:compileDebugKotlin` — BUILD SUCCESSFUL. Kein Gerätetest.

## Chat-Open-Crash nach Phase 5 (2026-11-25, Europe/Berlin)

Ursache und Fix: siehe „Weiterarbeit“ (`layerBackdrop` Feedback-Schleife). Compile SUCCESS. Gerät unauthorized → Smoke ausstehend.

## Chat-Chrome: immer Karten + Status-Scrim + Plus-Anker (2026-11-25, Europe/Berlin)

Nutzerwunsch: (1) Top/Bottom immer Karten; (2) Status-Scrim; (3) Plus-Menü; (4) Raumname; (5) Open-Lag.
Umsetzung: siehe „Weiterarbeit“. Compile SUCCESS.

## Chat-Polish: Datum, Jump, Shadow, Emoji-Sheet, Plus-Crash (2026-11-25, Europe/Berlin Abend)

1–5 wie zuvor. Compile SUCCESS.

## Emoji/Plus-Verfeinerung (2026-11-25, Europe/Berlin spät)

1. Emoji: Slide-up; ScrollableTabRow; Plus-Scrim full-screen. Compile SUCCESS.

## Emoji-Picker Feinschliff (2026-11-25, Europe/Berlin später Abend)

1. Kategorie-Icons 24dp.
2. Such-Pill rund, im Sheet; kein Compound-TextField-Focus-Chrome.
3. `imePadding` nur wenn Emoji-Picker **zu** — sonst Tastatur über dem Picker.

Compile `:libraries:emoji:impl`, `:features:messages:impl` SUCCESS.

## Phase 6 — Chat-Gestaltung und Raum-Profil (2026-11-25, Europe/Berlin Abend)

Umsetzung (WhatsApp-orientiert):

| Bereich | Dateien / Verhalten |
| :--- | :--- |
| Themes | `features/messages/impl/.../chatdesign/ChatDesignTheme.kt` — Katalog Featured/Nature/Animated |
| Prefs | `RoomChatDesignStore` / `DefaultRoomChatDesignStore` — DataStore pro `roomId` |
| CompositionLocal | `LocalChatDesign` — Bubble-Farbe + Backdrop |
| Raum-Profil-Sheet | `AetherRoomProfileSheet` — Handle, Half→Full, Avatar, „All settings“, Chatdesign-Grid |
| Picker-Karten | `ChatDesignPicker` — 3-Spalten-Vorschau mit Bubble-Preview |
| Handle | `AetherSheetDragHandle` — light grau / dark weiß; auch Emoji-Picker |
| Wiring | `MessagesState/Event/Presenter/View` — Open/Dismiss sheet, SetChatDesign; Raumname → Sheet |
| Bubbles | `MessageEventBubbleDefaults.backgroundBubbleColor` liest `LocalChatDesign` |
| Backdrop | In `MessagesViewContent` hinter Timeline, fixed |
| RoomDetails | `RoomDetailsSection` floating cards statt Divider-`PreferenceCategory` |
| Strings | `features/messages/impl/src/main/res/values/temporary.xml` |

Compile `:features:messages:impl:compileDebugKotlin`, `:features:roomdetails:impl:compileDebugKotlin` — BUILD SUCCESSFUL. Kein Gerätetest.

## Phase 6 Polish (2026-11-25, Europe/Berlin ~20:00)

Nacharbeit: Fullscreen-Back + Titel, Sheet-Redesign, Bubble-Kontrast. Compile SUCCESS.

## Room-Profil Glass-Nav (2026-11-25)

Sheet-Expand + Glass-Back; später durch Vollbild ersetzt.

## Raum-Profil Vollbild + Chatdesign-Shared (2026-11-26, Europe/Berlin)

1. **Sheet entfernt** (`AetherRoomProfileSheet` gelöscht). Raumname öffnet RoomDetails.
2. **Shared Chatdesign:** Catalog/Picker/`LocalChatDesign`/`ChatBubbleColors` → `libraries/designsystem/chatdesign`; Store → `preferences.api` + `DefaultRoomChatDesignStore` + `InMemoryRoomChatDesignStore`.
3. **Mehr Themes:** Ocean, Slate, Forest, Meadow, Rose, Lavender, Ember, Mist, Carbon, Aurora flow, Pulse; Categories Featured/Nature/Mood/Animated; DiagonalGradient-Backdrop.
4. **RoomDetails Redesign:** Avatar-Ring, floating cards 20dp + Border, Chatdesign-Sektion, Glass overflow menu.
5. **M3 Expressive Entscheidung:** nein — Glass/Yuno beibehalten (siehe Weiterarbeit).

Compile: designsystem, aetherglass, preferences:impl, messages:impl, roomdetails:impl — SUCCESS. Kein APK in dieser Anfrage.

## Visuelle Fixes Bubbles + weiße Leisten (2026-11-26, Europe/Berlin ~17:00)

User-Request: (1) Bubble-Farben überarbeiten, (2) weiße Leiste unten im Chat weg, (3) weiße Füllung unter Top-Karten im Raum-Profil weg, Memory aktualisieren.

| Fix | Dateien | Lösung |
| :--- | :--- | :--- |
| Bubbles | `ChatDesignTheme.kt`, `MessageEventBubble.kt`, `ChatDesignPicker.kt` | `otherBubbleColor` + Kontrast-Paare; Textfarben für own+other via Luminanz |
| Chat unten | `MessagesView.kt` | `navigationBarsPadding` vom Root entfernt; Canvas-`background` edge-to-edge; Padding am Composer |
| Raum-Profil | `RoomDetailsView.kt` | Scaffold ohne topBar; `containerColor = canvasColor`; Overlay-Chips |

Compile: designsystem / messages:impl / roomdetails:impl — BUILD SUCCESSFUL. Kein APK, kein Gerätetest.

## Chat/Edit Sheet + Custom BG + Top-Blur (2026-11-26, Europe/Berlin ~17:30)

Sieben User-Punkte: Menü-Animation, Edit-Sheet, Bubbles cleaner, Composer-Sichtbarkeit, Light/Dark, Custom-Bild, Top-Blur.

| Punkt | Kern-Dateien |
| :--- | :--- |
| Menü | `AetherGlassPopupMenu.kt` — Animatable scale/fade |
| Edit-Sheet | `RoomDetailsEditView.kt` floating sheet; Presenter speichert auch Chatdesign |
| Bubbles | `MessageEventBubble` 20dp; Overlay-Timestamp dunkles Pill |
| Composer | `ChatComposerColors.kt`, `TextComposer`/`SendButtonIcon` |
| Custom BG | `RoomChatDesignStore` URI; Catalog `custom`; GalleryPicker |
| Top-Blur | `AetherTopEdgeBlur.kt` in MessagesView + RoomDetailsView |

Compile der genannten Module SUCCESS. Kein APK/Gerätetest.

## Top-Blur + Raum-Profil-Crash (2026-11-26)

| Bug | Fix |
| :--- | :--- |
| Harte geblurrte Linie/Fläche oben | `AetherTopEdgeBlur` → Gradient-Vignette + Corner-Radials |
| Crash Profil (Teil 1) | `fillMaxSize`+`verticalScroll` → `fillMaxWidth` |
| Crash Profil (root cause) | `registerGalleryPicker` nicht in `launchMolecule`-Presenter; nur in `RoomDetailsNode.View` |

Gerätetest 19:10 Europe/Berlin: Profil öffnet stabil nach APK-Install.

## Nächste sinnvolle Schritte

Der ausführliche Einstieg steht oben unter „Weiterarbeit“. Kurz die offenen Punkte:

1. Gerätetest 2026-11-27: Custom Change/Remove, Edit-Sheet Overlay + Dismiss ohne Dialog, Scroll-Hide Chrome, Composer-Farben auf hellen/dunklen Designs + Custom-Foto.
2. Scroll-Ursache trennen: Debug gegen Release, und auf Android 12+ die Home-/Timeline-Aufnahme (`layerBackdrop`) getrennt vom Liquid-Glass-Schalter prüfen.
3. Optional: Thread-/Selection-Top-Bar ebenfalls Glas; Settings-Unterseiten floating cards.
4. Firebase/`google-services.json` und Pusher-App-Id, bevor Push mit beiden Apps geprüft wird.
5. Deep-Link-Chooser (`element:`, element.io): behalten oder `ELEMENT_LINKS_ENABLED = false`.
6. Fastlane außer en-US, falls ein Store-Eintrag kommt.
7. Screenshot-Baselines erst mit einem bewussten visuellen PR neu aufnehmen.

## Offene Punkte / Risiken

- Kein `assembleDebug` nach dem Redirect-Fix und nach der ABI-Einschränkung, kein Login gegen matrix.org in dieser Session. Der Nutzer muss neu bauen und installieren. Die Debug-APK ist dann nur arm64-v8a. Die Unit-Tests der Verifizierung decken den Presenter und die Views ab, nicht das Rust-SDK und nicht die OAuth-Registrierung.
- Wenn `recoverAndFixBackup` die Verification-State nicht auf `VERIFIED` setzt, bleibt der Nutzer auf dem Key-Screen und sieht den Fehler. Das ist absichtlich, statt in „anderes Gerät“ zu fallen.
- Der Recovery-Key-Screen hat keinen eigenen Abmelden-Button. Abmelden liegt auf dem Reset-Screen („Lost your recovery key?“). In den Settings ist `onSignOut` von Secure Backup ein No-Op (`LoggedInFlowNode`).
- Resource-Override des Namens gilt pro Locale. Locales ohne eigene Übersetzung fallen auf `values/` zurück. 40 `aether_overrides.xml` im App-Modul, nicht jede enthält alle 4 Keys.
- Neue Recovery-Texte: Englisch plus Deutsch. Andere Sprachen fallen auf Englisch zurück.
- Preview-Fixtures, die den App-Namen zeigen, heißen jetzt Aether X. Beispiel-Räume in Room-Directory und Join-Room heißen in den Previews weiter „Element X …“. Fastlane außer en-US sagt weiter Element X. Copyright-Header im Quelltext bleiben die Upstream-Header und sind nicht in der App sichtbar.
- Ein bereits installiertes Element X und Aether X teilen sich keine Daten. Sessions wandern nicht mit. Das ist Absicht.
- `isElement()` ist false. Offizielle Element-Telemetrie wird nicht benutzt.
- Gradle für die Tests lief mit dem vorhandenen Daemon-Cache, nicht mit einem frischen `GRADLE_USER_HOME` unter `G:\0_Dependencies\Android\`, damit die Abhängigkeiten nicht ein zweites Mal geladen werden.
