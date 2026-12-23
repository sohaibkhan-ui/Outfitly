# Outfitly - Smart Outfit Planner (Java Swing + SQLite)

## One-time setup in Eclipse
1. File > Import > General > Existing Projects into Workspace > select this folder > Finish.
2. Download the SQLite driver and put it in the `lib` folder (see `lib/README.txt`), then right-click the
   project > Refresh, and Project > Clean.
3. If Eclipse shows "JUnit 5" as missing: right-click the project > Build Path > Add Library > JUnit > JUnit 5.

## Run the app
Right-click `src/outfitly/Main.java` > Run As > Java Application.
The first run creates the database file `outfitly.db` in the project folder. Accounts, clothes, outfits and
the planner are saved there and are still there the next time you start the app. The app also remembers who
was logged in (log out to go back to the login screen).

## Run the unit tests
Right-click the `test` folder > Run As > JUnit Test. All tests use a throw-away in-memory database, so they
never touch your real data.

## Project layout
- `src/outfitly/model`    - User, ClothingItem, Outfit
- `src/outfitly/db`       - Database (connection + tables), UserDao, ClothingDao, OutfitDao, PlannerDao
- `src/outfitly/service`  - AuthService, ClothingService, OutfitService, PasswordHasher, ImageStore
- `src/outfitly/ui`       - screens, dialogs and shared components
- `test/outfitly/...`     - JUnit 5 tests (database, hashing, accounts, clothes, outfits and planner)
- `lib/`                  - the SQLite JDBC driver jar (you add it)
- `wardrobe/`             - clothing photos (only their paths are stored in the database)

## Database tables
users, clothing_items, outfits, outfit_items (which pieces are in which outfit), planner (outfit per day),
settings (remembered login). Every row is linked to its owner, and deleting something removes what depends on it
(ON DELETE CASCADE).

## Images
Only the pictures already in the project are used: `src/assets/images/*.jpg` and the photos you add yourself.
