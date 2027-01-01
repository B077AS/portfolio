<h1 align="center">
  <img src="src/main/resources/static/favicon.svg" alt="Portfolio icon" width="64"><br>
  Portfolio
</h1>

<p align="center">
  <b>William Solari's websites</b> - the portfolio, the Jolt site and the Summer site, in one <a href="https://github.com/B077AS/summer">Summer</a> application.
</p>

<p align="center">
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white">
  <img alt="Summer" src="https://img.shields.io/badge/Summer-0.2.0-E3242B">
  <img alt="Maven" src="https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white">
  <img alt="License: MIT" src="https://img.shields.io/badge/License-MIT-blue">
</p>

---

## The sites

| Site | Java (`com.williamsolari.*`) | Templates | Static files |
|------|------------------------------|-----------|--------------|
| [williamsolari.com](https://williamsolari.com) | `portfolio` | `templates/portfolio/` | `static/` |
| [jolt.williamsolari.com](https://jolt.williamsolari.com) | `jolt` | `templates/jolt/` | `static/jolt/` |
| [summer.williamsolari.com](https://summer.williamsolari.com) | `summer` | `templates/summer/` | `static/summer/` |

All use `config` (modules, links, what every page shows) and `github` (released versions, read every hour). The host name of a
request decides which site answers.

- The projects of the portfolio are in `portfolio/projects.json`.
- The documentation of Summer, Jolt and jpack is written in their own repositories, as Markdown in `summer-docs/pages/`,
  `jolt-docs/pages/` and `jpack-docs/pages/`. The website reads them from GitHub every 15 minutes and keeps a copy in
  `data/docs/`. The pages of jpack are on the Jolt site, under `/jpack/docs`. While writing, name the folders in
  `application-local.properties` (`docs.summer.folder`, `docs.jolt.folder`, `docs.jpack.folder`): a saved page is there on the
  next reload. `docs` does the work, `SummerLook` and `JoltLook` give it the HTML of each site.
- "New project" on the Summer site makes its zip from the files in `summer/new/`: `ProjectMaker` says which project gets which file. The tests
  build a few of them; after a change there, run all with `mvn test -Dtest=ProjectMakerTest -Dprojects.all=true`.
  Projects with Redis are only compiled, unless `-Dsummer.test.redis=redis://localhost:6379` names a server that their tests may use. Their `pom.xml` has
  the latest release of Summer, which `github` reads.
- The editor on the Summer home page shows a project that `ProjectMaker` makes (`ExampleProject`), and "Look inside" on "New project" the one that
  is chosen (`ProjectEditor`). `js/sky.js` gives its beach the hour of the visitor,
  and `js/way.js` shows in place of the scrollbar how far down the page is.
- The Jolt changelog is read from the `CHANGELOG.md` of the [Jolt repository](https://github.com/B077AS/jolt).

## Running locally

Requirements: **Java 25**.

Copy `src/main/resources/application-local.properties.example` to `application-local.properties` next to it and fill in the mail server, then:

```bash
./mvnw summer:dev                                          # restarts and reloads the browser when a file changes
./mvnw package && java -jar target/portfolio.jar           # the one jar that is deployed
```

Open `http://localhost:8080`, `http://jolt.localhost:8080` and `http://summer.localhost:8080`.

The reverse proxy in front has to pass on the `Host` header, `X-Forwarded-For` and `X-Forwarded-Proto`.

## License

This project is licensed under the [MIT License](LICENSE).
