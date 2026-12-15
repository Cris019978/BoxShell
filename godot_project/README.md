# BoxShell — Esqueleto Godot 4.3 para Android (Veyra Team)

Proyecto 100% local y sin conexión configurado para **GL Compatibility** en Android.

## Estructura
- `core/`: `level_state.gd` (Undo/Reset y fractura de reglas), `level_loader.gd` (`res://data/levels/`), `save_manager.gd` (`user://boxshell_progress.json`) y `game_session.gd`.
- `shells/`: `shell_base.gd`, `shell_2d.gd` / `shell_2d.tscn`, `shell_container.gd` / `shell_container.tscn`, y módulos base `shell_3d_stub.gd` y `shell_illusion_stub.gd`.
- `data/levels/`: niveles locales en JSON (`levels_index.json`, `level_01.json`, `level_02.json`, `level_03.json`).
- `ui/`: `splash.tscn` (reproduce la animación del GIF de inicio), `main_menu.tscn` (logo y selector de niveles).

## Compilación automática en GitHub
Al subir el repositorio a GitHub, el workflow `.github/workflows/godot-android-build.yml` compila y publica `BoxShell-debug.apk` como artefacto descargable en la pestaña **Actions**.
