# Unlimited Prompt

## First development milestone

The first milestone is a local Kotlin prompt catalog and in-memory library manager.

### Included

- 10 built-in Portuguese prompt templates.
- Categories for study, writing, programming, research, and daily tasks.
- Search by title, description, category, or prompt body.
- Stable IDs and placeholder replacement using keys such as `{{topic}}`.
- In-memory favorites.
- Add, update, and delete user-created templates.
- Built-in templates are protected from deletion.
- Custom template IDs must use the `custom-` prefix.

## Current capabilities

Use `PromptCatalog.all`, `findById`, `byCategory`, and `search` to access built-in templates. Use `PromptTemplate.render(values)` to fill placeholders.

Use `PromptLibrary` to combine built-in and custom templates, search the library, manage favorites, and perform custom-template CRUD operations.

## Important limitation

The library manager is currently in memory: custom templates and favorites are lost when its owning process is destroyed. Persistent storage is a separate future milestone and must use an explicit, documented storage design.

## Not implemented yet

- No ChatGPT screen or button integration.
- No Android clipboard action or UI.
- No persistent favorites or custom-template storage.
- No Morphe patch entry point.
- No APK-specific fingerprint or compatibility claim.

This module does not unlock paid features, increase quotas, or send prompt content to an external service.
