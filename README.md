# File Carving

A read-only binary recovery utility for contiguous files embedded in raw disk images.

<img src="docs/media/demo.gif" alt="Actual File Carving application demonstration" width="960">

<sub>Recorded from the Java desktop application using synthetic inputs. [Capture details](docs/capture.md) · [Still frames](docs/media)</sub>

## Run

Java 21+. Windows: open `run.bat`. Linux/macOS: `sh run.sh`. A source checkout builds with JDK 21 on first launch; the downloadable package includes a compiled JAR.

```sh
sh scripts/build.sh
java -jar dist/app.jar
```

## Processing path

<img src="docs/media/pipeline.svg" alt="File Carving processing stages" width="960">

## Recover a sample

Open `fixtures/sample.raw`, choose a new destination directory, and select **Recover files**. The fixture contains three real files starting near a 64 KiB boundary. The three original files are included for byte comparison; the captured run produced [this TSV report](docs/sample-recovery.tsv).

| Format | Boundary | Validation |
|---|---|---|
| PNG | Signature → IEND | Chunk CRC |
| JPEG | SOI → EOI | Marker structure |
| ZIP | Local header → EOCD | Central directory |
| PDF | Header → first EOF | Signature only |

The engine reads the source in read-only mode, identifies signatures, validates boundaries, writes candidates with unique offset-based names and records SHA-256, original offset and byte count in a TSV report. JPEG parsing handles stuffed bytes and skips APP payloads. Footer searches use 64 KiB blocks.

## Scope and limits

Contiguous recovery only; fragmented files, ZIP64 and incremental PDF are not fully supported. Default 256 MiB candidate limit (`-Dcarving.maxMiB=512` to change), 1,000 files and 10,000 candidates. Reaching a limit means results can be incomplete. CRC/marker checks do not prove that content is intact. Do not open unknown recovered files automatically. Scan only images you own or may examine and keep the source unchanged. Interrupted I/O may leave incomplete output: verify reports and hashes.

The regression test recovers real PNG/JPEG/ZIP fixtures and compares every byte with the originals.

## Verification

`sh scripts/build.sh` compiles the engine, desktop and tests, then runs the regression before packaging. The Windows equivalent is `scripts\build.bat`. See [local test output](docs/verification.txt). A GitHub Actions workflow is included for Linux and Windows; those hosted runs have not yet been executed.

```text
src/main/java/    engine + desktop
src/test/java/    regression + capture harness
docs/media/       actual captures + animated process diagram
scripts/          reproducible JDK build
```
