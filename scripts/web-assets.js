// Fonts and icons for the websites, from node_modules into target/web, which the build adds to the application.
// The main site's files are in static/, those of another site in static/<site>/.
const fs = require("fs");
const path = require("path");
const { PurgeCSS } = require("purgecss");

const resources = "src/main/resources";
const out = "target/web/static";

const plex = { "ibm-plex-sans": [400, 500, 600, 700], "ibm-plex-mono": [400, 500, 600] };

// icons: where a site uses the icon font, to keep only the icons it needs. The Summer site has its own few in icons.svg
const sites = [
  { folder: "", fonts: plex, icons: [`${resources}/templates/portfolio/**/*.html`, `${resources}/static/js/*.js`, `${resources}/portfolio/projects.json`] },
  { folder: "jolt", fonts: plex, icons: [`${resources}/templates/jolt/**/*.html`, `${resources}/jolt/docs/*.html`, `${resources}/static/jolt/js/*.js`] },
  { folder: "summer", fonts: { "pixelify-sans": [600], "figtree": [400, 500, 700], "jetbrains-mono": [400, 500] } },
];

async function build() {
  for (const { folder, fonts, icons } of sites) {
    const fontDir = path.join(out, folder, "fonts");
    fs.mkdirSync(fontDir, { recursive: true });
    for (const [family, weights] of Object.entries(fonts)) {
      for (const weight of weights) {
        const file = `${family}-latin-${weight}-normal.woff2`;
        fs.copyFileSync(path.join("node_modules/@fontsource", family, "files", file), path.join(fontDir, file));
      }
    }
    if (!icons) continue;

    const cssDir = path.join(out, folder, "css");
    fs.mkdirSync(cssDir, { recursive: true });
    fs.cpSync("node_modules/@mdi/font/fonts", fontDir, { recursive: true });
    const [used] = await new PurgeCSS().purge({ content: icons, css: ["node_modules/@mdi/font/css/materialdesignicons.css"] });
    fs.writeFileSync(path.join(cssDir, "icons.css"), used.css);
  }
}

build().catch((error) => {
  console.error(error);
  process.exit(1);
});
