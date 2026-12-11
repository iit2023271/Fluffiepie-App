# 🧁 Fluffiepie

**Cakes That Make Moments Magic** — the offline bakery app for [FluffiePie](https://fluffiepie.qzz.io).

Fluffiepie is a 100% local, offline Android app for running a bakery counter:
menu items, custom cake orders, customers, and a beautiful cake gallery —
no server, no login, no internet needed (except sending an order on WhatsApp).

## ✨ Features

- **Menu / Take Order** — Menu opens with **Custom Order** or **Show Menu**;
  uniform cake-gallery grid, search, category chips, filters, Trending carousel,
  sticky order bar with Details + Save Order
- **Custom Orders** — all details in one form: customer, cake design,
  inscription, reference photo (upload with crop, or choose from Cake Gallery),
  price, **advance paid + balance due**, pickup date/time;
  movable Save / Add to Current Order buttons
- **Orders** — sequential Order Numbers, Pending → Done → Completed,
  order/pickup/ready/delivered times, date filters with totals,
  tap any order for full details, edit, reorder, mark paid
- **Customers** — name/phone/address/notes, returning-customer auto-fill,
  history with total spent + balance, duplicate-proof (same phone = same customer),
  phone optional for walk-in orders
- **Cake Gallery** — Bakingo-style uniform gallery, category carousels,
  full-screen swipe left/right within a category, pinch zoom,
  cropped photo on card / original on tap, display names
- **Manage** — items, categories, shop settings in one place; live menu preview
  while adding a product; tap-price quick edit
- **Export** — customers (with all numbers), orders, and items to CSV;
  full backup export/import as JSON
- **WhatsApp** — after saving, send full order details to the customer's WhatsApp
- **Built for scale** — smooth with thousands of customers, items, and orders
  (paginated lists, debounced search, compressed photos)

## 📸 Screenshots

| Menu Choice | Cake Gallery | Full-Screen Viewer | Custom Order |
|---|---|---|---|
| ![Menu Choice](screenshots/01-menu-choice.png) | ![Cake Gallery](screenshots/02-cake-gallery.png) | ![Full-Screen Viewer](screenshots/03-fullscreen-viewer.png) | ![Custom Order](screenshots/04-custom-order.png) |

## 🎬 Demo

See `Fluffiepie-Demo.mp4` in the latest release assets.

## 📥 Install

Download `Fluffiepie-v3.5.apk` from Releases and install on Android.
Updates install in place over older versions, keeping all data.

## 🛠️ Build

Framework-only Android build (no Gradle): JDK 17 + Android SDK 34,
`aapt2 + javac + d8 + zipalign + apksigner` via `./build.sh`.
The app is a WebView shell (`src/.../MainActivity.java`) around a single
bundled offline web app (`assets/index.html`). Data is stored locally
on the phone. Signing keystore is **not** in this repo.

- Package: `com.crazyboss.briochecrumb`
- Version: 3.5 (versionCode 10)

## 📄 Licence

MIT — see [LICENSE](LICENSE). Changelog: [CHANGELOG.md](CHANGELOG.md)

Created by Reverse Boss
