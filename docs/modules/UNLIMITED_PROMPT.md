# Unlimited Prompt

## First development milestone

The first milestone is a local Kotlin prompt catalog. It provides:
- 10 built-in Portuguese prompt templates.
- Categories for study, writing, programming, research, and daily tasks.
- Search by title, description, category, or prompt body.
- Stable IDs for future UI and persistence layers.
- Placeholder replacement using keys such as `{{topic}}`.

## Current capabilities

The catalog can be called by future project code through `PromptCatalog.all`, `findById`, `byCategory`, and `search`. A selected template can be rendered with `PromptTemplate.render(values)`.

## Not implemented yet

- No ChatGPT screen or button integration.
- No persistent favorites or custom-template storage.
- No clipboard action or Android UI.
- No Morphe patch entry point.
- No APK-specific fingerprint or compatibility claim.

These items require the appropriate app integration and testing. This module does not unlock paid features, increase quotas, or send prompt content to an external service.
