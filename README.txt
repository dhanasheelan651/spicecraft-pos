SpiceCraft Restaurant POS v2 (Structured Folders)
===================================================

Folder Layout (no extra outer wrapper folder):
- src/SimplePOS.java   -> Java HTTP server + file database (orders_db.txt)
- web/index.html       -> Upgraded POS Frontend (Search, Veg filter, Discount, Notes, UPI QR, CSV export)
- bin/                 -> Output folder where SimplePOS.class is generated

How to Run in VS Code:
1. Extract this ZIP and open the extracted folder directly in VS Code.
2. Open the VS Code Terminal (Ctrl + ~).
3. Compile src/SimplePOS.java into bin/SimplePOS.class and start the server:
   javac -d bin src/SimplePOS.java; java -cp bin SimplePOS
4. Open http://localhost:8080 in your browser.
5. Terminal commands: type 'show' to see saved bills, 'clear' to reset DB, 'exit' to stop.
