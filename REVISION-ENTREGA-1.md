# Revisión de la Entrega 1

## Criterios de aceptación

| Criterio | Estado |
|---|---|
| `./gradlew assembleDebug` sin avisos de API obsoletas | Cumplido en GitHub Actions (28 nov 2026) |
| Transparencia y velocidad cambian toda la app en vivo | Programado; falta verlo en un teléfono |
| Rebote en todas las listas y se apaga con el interruptor | Programado (se activa en el tema); falta probarlo |
| Sin valores `.dp` / `.sp` sueltos fuera de los tokens | Cumplido (búsqueda sin resultados) |
| Lista de archivos y forma de probar | Aquí y en el README |

Las proporciones de los dibujos (miniaturas y manchas del fondo) y las constantes del cálculo del
rebote siguen dentro de sus archivos.

## Diferencias con la especificación y las referencias

Comparación hecha leyendo el código contra las imágenes, sin ver la app funcionando.

1. Título grande de 30 sp. La especificación pide unos 64 sp, pero en las imágenes se ve de unos 30.
2. Las tarjetas y filas son translúcidas sin desenfoque; solo desenfocan barras y hojas.
3. Apariencia añade el selector Oscuro / Claro / Automático.
4. "Color dinámico" viene apagado (en la imagen está encendido) para respetar el acento elegido.
5. En pantallas estrechas los 7 colores de acento ocupan dos filas.
6. La mini barra sale en las 4 pantallas principales; en la imagen de Biblioteca no aparece.
7. Plantillas muestra 6 (se añadió Planeación).
8. Iconos, deslizador, interruptor y hoja inferior son propios.
9. `core:ui` es un módulo añadido; `core:layout` y `core:docx` aún no existen; Room aún no se usa.
10. Radios, opacidad, desenfoque, espacios y píldora de selección: falta compararlos con capturas.

## API y versiones

Versiones comprobadas el 27 de noviembre de 2026. Compose queda fijado por el BOM 2026.11.01.

| Biblioteca | Versión | API principales | Notas |
|---|---|---|---|
| Android Gradle Plugin / Gradle | 9.5.1 / 9.9.2 | Kotlin integrado, `compileSdk { release(37) }` | compileSdk 37.1, targetSdk 36, minSdk 26 |
| Kotlin / KSP | 2.4.21 / 2.3.14 | | |
| Compose foundation | BOM | `OverscrollEffect`, `OverscrollFactory`, `LocalOverscrollFactory`, `BasicTextField` con `TextFieldState`, listas | El rebote dejó de ser experimental en versiones recientes; en las antiguas la API era otra |
| Compose animation | BOM | `spring`, `Animatable`, `AnimatedVisibility`, `SharedTransitionLayout` | La transición compartida fue experimental en versiones anteriores |
| Compose UI y Material 3 | BOM | semántica, nodos de modificador, `LocalResources`, esquemas de color | Se evita `ModalBottomSheet` (experimental) |
| Activity | 1.13.0 | `enableEdgeToEdge`, `SystemBarStyle`, `BackHandler` | `enableEdgeToEdge` aparece obsoleta en la rama en desarrollo: habrá que pasar a `WindowCompat` |
| Navigation Compose | 2.10.2 | rutas de texto, `NavHost` con transiciones de Atrás predictivo | |
| Lifecycle | 2.11.1 | `collectAsStateWithLifecycle`, `dropUnlessResumed`, `viewModelScope` | |
| DataStore | 1.3.0 | `PreferenceDataStoreFactory`, claves de preferencias | |
| Hilt / AndroidX Hilt | 2.60.1 / 1.4.0 | `@HiltViewModel`, `hiltViewModel` | Lleva `kotlin-metadata-jvm` para leer metadatos de Kotlin |
| Haze | 2.1.0 | `rememberHazeState`, `hazeSource`, `hazeBlur`, `HazeBlurStyle` | La serie 2 cambió la API respecto a la 1; no se usa la variante experimental |
| Coroutines | 1.11.0 | `Flow`, `StateFlow`, `Mutex` | |

La compilación con estas versiones se confirmó en GitHub Actions. La primera avisó de un
`BasicTextField` obsoleto; los campos de texto pasaron a la versión con `TextFieldState`.

Posible aviso de *lint*: en `AdelantoTheme` la comprobación de Android 12 para el color dinámico pasa
por una variable.

## Archivos del proyecto

```
.github/workflows/compilar-apk.yml
.gitignore
README.md
app/build.gradle.kts
app/src/main/AndroidManifest.xml
app/src/main/kotlin/com/adelanto/app/AdelantoApp.kt
app/src/main/kotlin/com/adelanto/app/AdelantoApplication.kt
app/src/main/kotlin/com/adelanto/app/AppViewModel.kt
app/src/main/kotlin/com/adelanto/app/BottomBars.kt
app/src/main/kotlin/com/adelanto/app/MainActivity.kt
app/src/main/kotlin/com/adelanto/app/navigation/AdelantoNavHost.kt
app/src/main/kotlin/com/adelanto/app/navigation/Navigation.kt
app/src/main/kotlin/com/adelanto/app/navigation/Routes.kt
app/src/main/res/drawable/ic_launcher_foreground.xml
app/src/main/res/mipmap-anydpi/ic_launcher.xml
app/src/main/res/values/colors.xml
app/src/main/res/values/strings.xml
app/src/main/res/values/themes.xml
build-logic/build.gradle.kts
build-logic/settings.gradle.kts
build-logic/src/main/kotlin/com/adelanto/buildlogic/AndroidApplicationConventionPlugin.kt
build-logic/src/main/kotlin/com/adelanto/buildlogic/AndroidComposeConventionPlugin.kt
build-logic/src/main/kotlin/com/adelanto/buildlogic/AndroidFeatureConventionPlugin.kt
build-logic/src/main/kotlin/com/adelanto/buildlogic/AndroidHiltConventionPlugin.kt
build-logic/src/main/kotlin/com/adelanto/buildlogic/AndroidLibraryConventionPlugin.kt
build-logic/src/main/kotlin/com/adelanto/buildlogic/Catalog.kt
build-logic/src/main/kotlin/com/adelanto/buildlogic/KotlinLibraryConventionPlugin.kt
build.gradle.kts
core/designsystem/build.gradle.kts
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/ChromeState.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/DocumentRow.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/DocumentThumbnail.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassAvatar.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassBackground.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassBadge.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassBar.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassBottomNav.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassCard.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassChip.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassDivider.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassIconButton.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassMiniBar.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassPreview.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassScaffold.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassSearchField.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassSheet.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassSlider.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassTextField.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GlassToggle.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/GroupShape.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/SectionHeader.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/SettingsRow.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/SheetAction.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/components/ToggleRow.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/glass/GlassElevation.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/glass/GlassModifier.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/glass/LocalHazeSource.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/glass/SoftShadow.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/icons/AdelantoIcons.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/BounceNode.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/BounceOverscrollEffect.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/BounceOverscrollFactory.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/BounceSignal.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/MotionMath.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/PressClickable.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/RubberBand.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/ScrollHideTracker.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/SharedDocument.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/Springs.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/motion/StaggeredAppear.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/theme/AdelantoTheme.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/theme/GlassAccent.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/theme/GlassPalette.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/theme/GlassSettings.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/theme/GlassTypography.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/theme/SystemAnimations.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/tokens/GlassMath.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/tokens/GlassTokens.kt
core/designsystem/src/main/kotlin/com/adelanto/core/designsystem/tokens/MotionTokens.kt
core/designsystem/src/test/kotlin/com/adelanto/core/designsystem/motion/MotionLogicTest.kt
core/designsystem/src/test/kotlin/com/adelanto/core/designsystem/motion/RubberBandTest.kt
core/engine/build.gradle.kts
core/engine/src/main/kotlin/com/adelanto/core/engine/DefaultCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/Editor.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/EditorState.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/clipboard/ClipboardCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/command/Command.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/command/CommandArgs.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/command/CommandRegistry.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/format/FormatCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/history/History.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/insert/ImageCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/layout/LayoutCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/paragraph/ListCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/paragraph/ParagraphCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/review/ReviewCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/search/SearchCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/selection/SelectionCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/style/StyleCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/table/TableCommands.kt
core/engine/src/main/kotlin/com/adelanto/core/engine/text/TextCommands.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/ClipboardSearchReviewTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/CommandRegistryTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/Fixtures.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/FormatCommandsTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/HistoryTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/ObjectCommandsTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/ParagraphCommandsTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/RandomEditingTest.kt
core/engine/src/test/kotlin/com/adelanto/core/engine/TextCommandsTest.kt
core/model/build.gradle.kts
core/model/src/main/kotlin/com/adelanto/core/model/Document.kt
core/model/src/main/kotlin/com/adelanto/core/model/block/Blocks.kt
core/model/src/main/kotlin/com/adelanto/core/model/block/Paragraph.kt
core/model/src/main/kotlin/com/adelanto/core/model/block/Table.kt
core/model/src/main/kotlin/com/adelanto/core/model/edit/RangeEditing.kt
core/model/src/main/kotlin/com/adelanto/core/model/edit/Spans.kt
core/model/src/main/kotlin/com/adelanto/core/model/edit/TableEditing.kt
core/model/src/main/kotlin/com/adelanto/core/model/list/ListLabels.kt
core/model/src/main/kotlin/com/adelanto/core/model/list/Numbering.kt
core/model/src/main/kotlin/com/adelanto/core/model/page/Page.kt
core/model/src/main/kotlin/com/adelanto/core/model/position/Positions.kt
core/model/src/main/kotlin/com/adelanto/core/model/review/Annotations.kt
core/model/src/main/kotlin/com/adelanto/core/model/review/RevisionResolver.kt
core/model/src/main/kotlin/com/adelanto/core/model/search/TextSearch.kt
core/model/src/main/kotlin/com/adelanto/core/model/style/Formats.kt
core/model/src/main/kotlin/com/adelanto/core/model/style/StyleSheet.kt
core/model/src/main/kotlin/com/adelanto/core/model/text/Text.kt
core/model/src/test/kotlin/com/adelanto/core/model/DocumentTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/Fixtures.kt
core/model/src/test/kotlin/com/adelanto/core/model/ListLabelsTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/ParagraphTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/RangeEditingTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/RevisionTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/StyleSheetTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/TableEditingTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/TextSearchTest.kt
core/model/src/test/kotlin/com/adelanto/core/model/TextTest.kt
core/ui/build.gradle.kts
core/ui/src/main/kotlin/com/adelanto/core/ui/AppearanceMapping.kt
core/ui/src/main/kotlin/com/adelanto/core/ui/CreateDocumentSheet.kt
core/ui/src/main/kotlin/com/adelanto/core/ui/DocumentAppearance.kt
core/ui/src/main/kotlin/com/adelanto/core/ui/DocumentListRow.kt
core/ui/src/main/kotlin/com/adelanto/core/ui/MainDestination.kt
data/build.gradle.kts
data/src/main/kotlin/com/adelanto/data/di/DataModule.kt
data/src/main/kotlin/com/adelanto/data/documents/DocumentRepository.kt
data/src/main/kotlin/com/adelanto/data/documents/DocumentSearch.kt
data/src/main/kotlin/com/adelanto/data/documents/InMemoryDocumentRepository.kt
data/src/main/kotlin/com/adelanto/data/documents/SampleDocuments.kt
data/src/main/kotlin/com/adelanto/data/format/DateLabels.kt
data/src/main/kotlin/com/adelanto/data/model/DocumentSummary.kt
data/src/main/kotlin/com/adelanto/data/model/TemplateKind.kt
data/src/main/kotlin/com/adelanto/data/preferences/AppearancePreferences.kt
data/src/main/kotlin/com/adelanto/data/preferences/DataStorePreferencesRepository.kt
data/src/main/kotlin/com/adelanto/data/preferences/EditingPreferences.kt
data/src/main/kotlin/com/adelanto/data/preferences/PreferencesCodec.kt
data/src/main/kotlin/com/adelanto/data/preferences/PreferencesRepository.kt
data/src/main/kotlin/com/adelanto/data/preferences/ProfilePreferences.kt
data/src/test/kotlin/com/adelanto/data/documents/DocumentSearchTest.kt
data/src/test/kotlin/com/adelanto/data/documents/InMemoryDocumentRepositoryTest.kt
data/src/test/kotlin/com/adelanto/data/format/DateLabelsTest.kt
feature/editor/build.gradle.kts
feature/editor/src/main/kotlin/com/adelanto/feature/editor/EditorScreen.kt
feature/editor/src/main/kotlin/com/adelanto/feature/editor/EditorViewModel.kt
feature/home/build.gradle.kts
feature/home/src/main/kotlin/com/adelanto/feature/home/FeaturedCard.kt
feature/home/src/main/kotlin/com/adelanto/feature/home/Greeting.kt
feature/home/src/main/kotlin/com/adelanto/feature/home/HomeScreen.kt
feature/home/src/main/kotlin/com/adelanto/feature/home/HomeUiState.kt
feature/home/src/main/kotlin/com/adelanto/feature/home/HomeViewModel.kt
feature/home/src/main/kotlin/com/adelanto/feature/home/TemplateShortcuts.kt
feature/home/src/test/kotlin/com/adelanto/feature/home/GreetingTest.kt
feature/library/build.gradle.kts
feature/library/src/main/kotlin/com/adelanto/feature/library/CreateCard.kt
feature/library/src/main/kotlin/com/adelanto/feature/library/DocumentMenuSheet.kt
feature/library/src/main/kotlin/com/adelanto/feature/library/LibraryFilter.kt
feature/library/src/main/kotlin/com/adelanto/feature/library/LibraryScreen.kt
feature/library/src/main/kotlin/com/adelanto/feature/library/LibraryUiState.kt
feature/library/src/main/kotlin/com/adelanto/feature/library/LibraryViewModel.kt
feature/library/src/main/kotlin/com/adelanto/feature/library/UndoBar.kt
feature/library/src/test/kotlin/com/adelanto/feature/library/LibraryFilterTest.kt
feature/settings/build.gradle.kts
feature/settings/src/debug/kotlin/com/adelanto/feature/settings/MotionLab.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/AboutScreen.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/AccentCard.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/AppearanceScreen.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/AppearanceViewModel.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/BackButton.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/EditingScreen.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/EditingViewModel.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/GlassSliderCards.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/ProfileCard.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/SectionLabel.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/SettingsScreen.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/SettingsViewModel.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/StageNoticeScreen.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/StyleCard.kt
feature/settings/src/main/kotlin/com/adelanto/feature/settings/SupportBar.kt
feature/settings/src/main/res/raw/licencia_apache_2.txt
feature/settings/src/release/kotlin/com/adelanto/feature/settings/MotionLab.kt
feature/templates/build.gradle.kts
feature/templates/src/main/kotlin/com/adelanto/feature/templates/TemplateCard.kt
feature/templates/src/main/kotlin/com/adelanto/feature/templates/TemplateCatalog.kt
feature/templates/src/main/kotlin/com/adelanto/feature/templates/TemplatesScreen.kt
feature/templates/src/main/kotlin/com/adelanto/feature/templates/TemplatesUiState.kt
feature/templates/src/main/kotlin/com/adelanto/feature/templates/TemplatesViewModel.kt
feature/templates/src/test/kotlin/com/adelanto/feature/templates/TemplateCatalogTest.kt
gradle.properties
gradle/libs.versions.toml
gradle/wrapper/gradle-wrapper.jar
gradle/wrapper/gradle-wrapper.properties
gradlew
gradlew.bat
settings.gradle.kts
tools/verificar.sh
```
