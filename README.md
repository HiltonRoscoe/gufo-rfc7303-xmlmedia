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
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```
