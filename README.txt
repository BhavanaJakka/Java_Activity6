# Blush & Bloom – Beauty Boutique

A Java Swing shopping-store mini-project. It uses local text-file storage and does not need MySQL or external libraries.

## Requirements
- JDK 17 or later (JDK 8+ should also work)
- VS Code with the Extension Pack for Java, or any terminal

## Run in VS Code
1. Extract `BlushAndBloom_Source.zip`.
2. Open the extracted `BlushAndBloom` folder in VS Code (`File > Open Folder`).
3. Open `Main.java`.
4. If VS Code asks to install Java support, install **Extension Pack for Java**.
5. Open Terminal > New Terminal.
6. Compile:
   `javac Main.java`
7. Run:
   `java Main`

The app creates `data/orders.txt` automatically after the first successful order. Keep the `data` folder with your project if you want to retain order history.

## Features
- Home screen and category navigation
- Product catalogue, search and category filter
- Product details
- Shopping cart with quantity controls and removal
- Checkout with customer details and demo payment choice
- Order confirmation and receipt
- Persistent order history using a text file

## Notes
- Payment is simulated only. No real UPI transaction or payment gateway is connected.
- Product artwork uses built-in decorative symbols so the project runs without downloading image assets.
- The ₹100 discount applies to carts with a subtotal of ₹1,000 or more.
