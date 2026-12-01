# AI usage notes

Complete this document honestly before submission.

## Tools and models

- Tool(s): [write the AI coding assistant(s) actually used]
- Model(s): [write the model names actually used]

## Agent instructions

- [List any committed `AGENTS.md`, `CLAUDE.md` or editor rules. Write `None` if none were used.]

## Plan/specification

- The implementation plan was to build a native Kotlin Android client, a Node.js/TypeScript API, a replaceable product data-source abstraction and a replaceable email-provider abstraction.
- Android communicates only with the local backend through Retrofit.
- Search is available on Home and Category; category search is scoped to the selected category.
- Enquiry uses a bottom sheet and inline success state.

## Key prompts or decisions

Record 3–5 actual prompts/decisions that shaped the implementation:
1. [Add actual prompt/decision]
2. [Add actual prompt/decision]
3. [Add actual prompt/decision]

## AI output reviewed or corrected

Describe at least one real issue you caught while reviewing AI output, how you verified it, and what you changed. Do not invent an example.

## Ownership

I reviewed the generated code, ran the application and tests, verified the API flows, and can explain the architectural decisions and implementation.
