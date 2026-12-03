# gUFO-RFC 7303 XML Media Types

A gUFO specification ontology of RFC 7303, XML Media Types, July 2014. Namespace `https://hiltonroscoe.com/ns/gufo/xmlmedia#`. Turtle prefix `xmlmedia`.

Media types are individuals of `xmlmedia:MediaType`. The five registrations are `application/xml`, `text/xml`, `application/xml-external-parsed-entity`, `text/xml-external-parsed-entity`, and `application/xml-dtd`. Later specifications cite this ontology. They do not declare another media-type class.

The gate is `com.hiltonroscoe.gufo:gufo-harness` at the commit in `ci/upstream.lock` (current master, not tag `v0.1.0`). This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary.

## Edition

RFC 7303, July 2014. The pinned copy is `references/rfc7303.txt`. The gate re-extracts that text and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`.

The spine imports gUFO and `https://hiltonroscoe.com/ns/gufo/markup#` only. XML 1.0 is a citation: section 7 allows XML 1.1 and any compatible edition, and gUFO-XML models the Fifth Edition of 26 November 2008. The citation record is `ontology/citations.ttl`. The alignment module does not import the XML ontology.

## Gate

```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies the markup import.

Definitions in the Turtle are original wording. `xmlmedia:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.

## Event-B

Camille text under `eventb/` is the behavioral source. The Rodin job translates it and discharges the proof obligations. A Rodin save is not committed. The job is not a required check. The ontology gate does not load `eventb/`.

`eventb/bom-authority/` is the clause 3.2 rule that a leading byte-order mark is authoritative when it is present. `eventb/charset-authority/` is the rule that, with no byte-order mark, a charset parameter is authoritative when it is present. The two constraint individuals stay in the spine. Sections 8 and C.3 restate those rules.

`eventb/bom-strip/`, `eventb/bom-add/`, `eventb/bom-transcode-utf16/`, and `eventb/bom-transcode-utf32/` are the clause 3.3 conversions that must remove a mark, add a mark, or transcode a UTF-8 mark. UTF-32 uses the same determined rules. The closure declares no charset or transport class, so those conditions are boolean parameters. `xmlmedia:Utf16NotEndianLabelled` and `xmlmedia:Utf16EndianLabelled` stay the roles in the spine.

`eventb/charset-withhold/` is the clause 3.1 prohibition on supplying a charset parameter whose encoding is not reliably known. Supplying one when it is known is not required.

`eventb/binary-transfer/` is the clause 9.1 rule that binary data on an 8-bit clean transport is base64. The other registrations repeat that encoding consideration. `eventb/http-transfer/` is the rule that a content transfer encoding is not possible on HTTP.

Quoted-printable or base64 on a 7-bit transport, recommendations and optional choices, and the XPointer and XML procedures are recorded. The spine imports gUFO and markup only, so `https://hiltonroscoe.com/ns/gufo/xml#` and `https://hiltonroscoe.com/ns/gufo/xptr#` are not carriers. Classifications and the media-type restrictions stay in the spine.

## Layout

```
references/rfc7303.txt          pinned RFC 7303 text
ontology/foundational.ttl       spine. One media-type class and its individuals
ontology/foundational-abox.ttl  examples
ontology/alignment.ttl          markup:alignsWith, no XML import
ontology/citations.ttl          cited and modeled editions, outside the spine reasoner
ontology/clauses.ttl            leaf manifest
ontology/coverage.ttl           one Coverage- entry per leaf
ontology/extracted-manifest.txt re-extraction of references/
ontology/provisions.tsv         requirement rows from that extraction
cq/                             competency-question catalog the gate executes
docs/clause-map.md              clause to phase map
eventb/                         Camille refinements and coverage rows
tests are under src/test/java
skills/ontology-inconsistency-triage/
skills/eventb-spec-reading/
ci/gate.ps1
```
