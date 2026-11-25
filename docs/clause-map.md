# Clause-to-phase map

RFC 7303, XML Media Types, July 2014. The pinned copy is `references/rfc7303.txt`, the RFC Editor text publication. The HTML rendering has no heading elements the extractor reads, so the text publication is the edition the gate re-extracts. No corrigendum is in force. This specification obsoletes RFC 3023 and updates RFC 6839.

## How this ontology refers to others

| Document | Cited edition | Ontology and modeled edition | Test and row |
|---|---|---|---|
| gUFO | — | `http://purl.org/nemo/gufo#` | Import. Not a reference-table row for a publication |
| markup | — | `https://hiltonroscoe.com/ns/gufo/markup#` | Import. Publication, formal language, constraint, violation, amends, and alignsWith stay there |
| XML 1.0 | Fifth Edition, November 2008, latest version, and section 7's compatible editions including XML 1.1 | `https://hiltonroscoe.com/ns/gufo/xml#` models XML 1.0 Fifth Edition, 26 November 2008 | T2. Citation in `ontology/citations.ttl`. The spine does not import it. This owner axiom is false: a Fifth Edition document entity is not an XML MIME entity that may carry XML 1.1. `markup:alignsWith` in `ontology/alignment.ttl`. Not a subclass |
| XML 1.1 | Second Edition, September 2006 | no ontology | T4. Citation. No classes. No import |
| XML Base | Second Edition, 28 January 2009 | no ontology | T4. The base-URI leaf is recorded. No URI class |
| XPointer Framework | 25 March 2003 | no ontology | T4. Fragment leaves are recorded. No pointer classes |
| XPointer element() | 25 March 2003 | no ontology | T4. Recorded with the fragment leaves |
| RFC 3986 | January 2005 | `https://hiltonroscoe.com/ns/gufo/uri#` has no ontology yet | T4. Citation. No URI class |
| RFC 3987 | January 2005 | no ontology | T4. Citation. No IRI class |
| RFC 2119 | March 1997 | no ontology | T4. The publication individual is `xmlmedia:rfc2119`. No requirements-language class |

Queue edges to XML 1.0 and markup are dependency edges. They are not, by themselves, `owl:imports`.

Media types are individuals of `xmlmedia:MediaType`. Later specifications cite `https://hiltonroscoe.com/ns/gufo/xmlmedia#`. They do not declare another media-type class.

## Phases

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/foundational.ttl` | The section tree of the pinned text. Encoded leaves name a term. Recorded leaves name an expressivity limit or a missing owner |

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`. One entry per leaf.

## Type / token

A media type is an abstract individual of one class. The five registrations are individuals, not subclasses. `+xml` is a structured-syntax suffix, not a second media-type class. An XML MIME entity is a functional complex. A charset parameter and a leading byte-order mark are qualities. Their literals use `gufo:hasQualityValue`. A link is not modeled here. The element that would spell a declaration is not the external DTD subset.
