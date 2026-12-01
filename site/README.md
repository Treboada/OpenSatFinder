# The landing page of the F-Droid repository

`index.html` and `style.css` are the page served at
<https://treboada.github.io/OpenSatFinder/>; `build.sh` is what turns them into the tree that
gets published.

The page is not written into the workflow on purpose: it is a file you can open in a browser,
review in a pull request and diff. The workflow only runs `site/build.sh`, which

1. copies the page and the images it shows (the icon and three screenshots, taken from the
   fastlane listing so both cannot drift),
2. copies beside it the `repo/` directory that `fdroid update` has just produced,
3. fills `__VERSION__` from the APK actually in that repository, `__FINGERPRINT__` from the key
   that signs the index, and `__REPO_URL__`,
4. refuses to hand over the tree if the index, the APK or the image is missing, or if a
   placeholder is left,
5. and only then does the workflow force-push `gh-pages`.

Point 4 is what keeps the F-Droid repository safe: a broken page fails the job before anything
is published, and the previous `gh-pages` stays as it was.

## Previewing it

```bash
site/build.sh /tmp/site ./repo 'FD:79:B2:59:BE:2D:22:9D:E7:D1:06:81:BD:51:50:03:50:57:D1:17:A4:7A:77:ED:56:F9:17:2F:DB:04:B6:A0'
python3 -m http.server --directory /tmp/site 8000
```

Open <http://localhost:8000>, and again with the system in dark mode. `./repo` is a directory
built by `fdroid update`; to get one without running it, take the published one:

```bash
git archive releases/gh-pages repo | tar -x -C /tmp/repo-tree
site/build.sh /tmp/site /tmp/repo-tree/repo '<fingerprint>'
```

## The QR code

`assets/repo-qr.svg` carries the repository address, so a phone adds it by pointing the
F-Droid client's scanner at the screen. It is a file in the repository, not a call to a QR
service: the page does not talk to anyone.

It is drawn black on transparent, so `style.css` puts a white card behind it; without that the
modules would vanish in the dark scheme. Should the repository address ever change, regenerate
it - either encoder does, both were checked to produce the same payload:

```bash
qrencode -t SVG -l M -m 4 -o site/assets/repo-qr.svg 'https://treboada.github.io/OpenSatFinder/repo'
```

## What the page must keep

- **No scripts, no fonts, no external requests.** The page promises what the app promises -
  the QR code is a local file for the same reason.
- **The QR code sits on white**, whatever the scheme: dark modules on a dark card read as
  nothing.
- **Relative paths only**, so it works from Pages and from a local server alike.
- **The fingerprint has to stay in a placeholder**, never typed into the HTML: it is the one
  thing on the page that would mislead a reader if it went stale.
