# Local translation workflow

The `LocalTranslationWorkflow` module builds a structured translation prompt from
user-provided text and language/tone options. The user can save the prompt with
`LocalTemplateStore` or paste it into a translation provider they choose.

## Scope and limitations

- Prompt construction is local and does not require an API key.
- No translation provider or network request is bundled.
- Actual translation quality and availability depend on the provider the user
  chooses and the limits of that provider/account.
- This module does not remove ChatGPT or third-party usage limits.
- Text is not uploaded by this helper; the user controls any later handoff.
