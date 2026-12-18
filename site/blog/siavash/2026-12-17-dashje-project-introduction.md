# Dashje Project Introduction

Initial idea of Dashje was suggested by [Kira Howe](https://clojurecivitas.org/Kira_Howe.html) during [SciNoj-light](https://clojurecivitas.org/conferences/scinoj_light_1/notes/hallway_track.html) conference at her talk **Building a Data Science Ecosystem in Clojure - Kira Howe** hat we need to have something like [Python/R shiny](https://shiny.posit.co/py/) dashboard builder.

![An Example shiny dashboard](dashboard-tips.png)

## Why we need Dashje

As Clojure competitor datascience ecosystem R/Python, has rubust & easy to use tool for dashboard building like Shiny, clojure should have one too.

As we are on the lower hand of the datascience ecosystem compared to R/Python, our tool should be even better and faster and cheaper alternative for clojure datascientists.

## What should be Dashje

Dashbje could be dashboard builder with following features:
1. Easy to use for Clojurists.
2. Easy to package dashboard as a standalone application.
3. LLM friendly : generate dashboard with prompt like what Shiny does.
4. Extensible with custom widgets and components.
5. Multiple data source support.
6. Enable none-clojursits to build dashboard
7. Add DND (Drag and Drop) support for building dashboards.
8. Add some ETL (Extract, Transform, Load) capabilities.
9. Data analysis algorithm capability included.


## Projects which Dashje aims to have their capabilities


- [Shiny](https://shiny.posit.co/py/)
- [Retool](https://retool.com/)
- **Visual studio light switch** (discontinued) was very good at fast prototyping
- [IBM SPSS Modeler](https://www.ibm.com/products/spss-modeler)
- [UIJE](https://clojurecivitas.org/scicloj/clay/ideas/uije2.html) a light weith library which is introduced by [timothy pratley](https://clojurecivitas.org/Timothy_Pratley.html)


## What libraries/Tools Dashje using

Dashje is using following libraries and tools:
- [Datalevin](https://github.com/juxt/datalevin) for datasource management & querying.
- [Plotje](https://scicloj.github.io/plotje/) for charting.
- [Reagent](https://reagent-project.github.io/) for building reactive UI.
- SciCloj tech.ml ecosystem for machine learning and data analysis.
- [Polylith](https://polylith.gitbook.io/polylith) for modular architecture and code organization.

## Roadmap

Project milestone:
- Code to Dashboard: end of 2026
- Standalone packaging & Beta version delivery: January 2027
- ETL capabilities
- Data analysis algorithm capability
- External DSL for none-clojurists
- DND support


## Delivery date

Initital delivery of beta version is on January 2027

## Project Contributers

Cvetomir Dimov
Siavash Mohammady

## Acknowledgements

We would like to thank [Kira Howe](https://clojurecivitas.org/Kira_Howe.html) for suggesting the initial idea of Dashje and inspiring us to build a Clojure-based dashboard builder. We also acknowledge the contributions of the SciCloj community for their support and valuable discussions specially **Daniel Slutsky** & **Timothy Pratley**.