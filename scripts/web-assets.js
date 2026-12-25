// Fonts and icons for the websites, from node_modules into target/web, which the build adds to the application.
// The main site's files are in static/, those of another site in static/<site>/.
const fs = require("fs");
const path = require("path");
const { PurgeCSS } = require("purgecss");

const resources = "src/main/resources";
const out = "target/web/static";

const sites = [
  { folder: "", uses: [`${resources}/templates/portfolio/**/*.html`, `${resources}/static/js/*.js`, `${resources}/portfolio/projects.json`] },
  { folder: "jolt", uses: [`${resources}/templates/jolt/**/*.html`, `${resources}/jolt/docs/*.html`, `${resources}/static/jolt/js/*.js`] },
];

const fonts = [
  { family: "ibm-plex-sans", weights: [400, 500, 600, 700] },
  { family: "ibm-plex-mono", weights: [400, 500, 600] },
];

async function build() {
  for (const { folder, uses } of sites) {
    const fontDir = path.join(out, folder, "fonts");
    const cssDir = path.join(out, folder, "css");
    fs.mkdirSync(fontDir, { recursive: true });
    fs.mkdirSync(cssDir, { recursive: true });

    for (const { family, weights } of fonts) {
      for (const weight of weights) {
        const file = `${family}-latin-${weight}-normal.woff2`;
        fs.copyFileSync(path.join("node_modules/@fontsource", family, "files", file), path.join(fontDir, file));
      }
    }
    fs.cpSync("node_modules/@mdi/font/fonts", fontDir, { recursive: true });

    // only the icons that the site uses
    const [icons] = await new PurgeCSS().purge({ content: uses, css: ["node_modules/@mdi/font/css/materialdesignicons.css"] });
    fs.writeFileSync(path.join(cssDir, "icons.css"), icons.css);
  }
}

build().catch((error) => {
  console.error(error);
  process.exit(1);
});
