# Coding Language Pack Manager Tree

Status: PLANNED — catalog only; no parser, language server, compiler or language pack is installed.

```text
LANGUAGE PACK MANAGER
├── Language catalog
│   ├── Canonical ID / aliases / file extensions
│   ├── Language family and syntax class
│   ├── Version / dialect / platform matrix
│   └── Support level L0–L5 (evidence-backed)
├── Project detector
│   ├── Filename / extension signals
│   ├── Project manifests and lockfiles
│   ├── Build files and SDK markers
│   ├── Multi-language / generated / vendored file classification
│   └── Owner override and confidence
├── Pack resolver
│   ├── Required docs and knowledge
│   ├── Parser / grammar
│   ├── LSP server and protocol adapter
│   ├── Compiler / interpreter / runtime
│   ├── Build / package manager
│   ├── Formatter / linter / type checker
│   ├── Test runner / debugger / profiler
│   └── Static/security analysis
├── Provenance and compatibility
│   ├── Exact source, publisher, version and checksum
│   ├── Separate code / grammar / rule / docs / model license
│   ├── Dependencies / SBOM / security advisories
│   ├── Android API / ABI / Windows support
│   ├── Offline/network/telemetry profile
│   └── CPU / RAM / storage / battery profile
└── Pack lifecycle
    ├── Catalog → research → owner approval
    ├── Pin and verify exact components
    ├── Install only through approved mechanism
    ├── Run compatibility and regression corpus
    ├── Raise capability level only with evidence
    └── Update / deprecate / rollback with full audit
```

## Pack lifecycle states

CATALOG_ONLY → RESEARCH_REQUIRED → APPROVAL_PENDING → APPROVED → INSTALLED → TESTED → VERIFIED. BLOCKED, REJECTED and DEPRECATED are explicit terminal/side states. A catalog row is not a pack implementation.

No single parser, LSP ecosystem, static analyzer or code model is treated as universal. The catalog is extensible; new dialects/versions need separate pack records and verification. Related: [Language catalog](../CODING/LANGUAGE_PACK_CATALOG.md), [pack template](../CODING/LANGUAGE_PACK_SPEC_TEMPLATE.md), [tool research register](../REGISTRIES/TOOL_RESEARCH_REGISTER.md).