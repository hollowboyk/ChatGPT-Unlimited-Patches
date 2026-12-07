# Unlimited Translator

## Implemented local foundation

- Conservative language-tag validation.
- Translation request validation, including non-empty text and distinct source/target tags.
- Lossless text chunking for services with input-size limits.
- Chunk boundaries prefer paragraphs, then sentence boundaries, then whitespace.
- UTF-16 surrogate pairs are kept intact.
- Unit tests cover common language tags, invalid requests, chunk limits, exact reassembly, and Unicode boundaries.

## Not yet complete

- No translation engine or offline language model is included.
- No external translation API is configured.
- No ChatGPT UI or Morphe patch integration exists.
- No on-device verification has been completed.

The module remains IN_DEVELOPMENT. A future provider must be explicitly selected, authorized, privacy-documented, and tested. This helper alone does not translate text.
