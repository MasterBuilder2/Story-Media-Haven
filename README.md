# Story Media Haven

Story Media Haven is a media rating platform where users can share their opinions on their favorite movies and books.
This repository contains the source code and documentation for the design and implementation for this project.

## How to run the program
Currently, the application consists of two separate screens: `TitleSearch` and `LoginPanel`. 
Until these components are merged, you will need to set up **two separate Run Configurations** in IntelliJ IDEA to test each screen individually.

### Prerequisites
* **Java JDK:** Version 25 or higher
* **JavaFX SDK:** Downloaded and extracted locally on your machine.

### Clone the Repository

Open your terminal or command prompt and run:

git clone https://github.com/MasterBuilder2/Story-Media-Haven

cd Story-Media-Haven

### IntelliJ Setup Instructions

Repeat the following steps for both **`TitleSearch`** and **`LoginPanel`**:

1. **Open Run Configurations:**
   In the top-right toolbar of IntelliJ, click on the current run configuration dropdown and select **Edit Configurations...**
2. **Create a New Configuration:**
   Click the **`+`** (Add New Configuration) button in the top-left corner and select **Application**.
3. **Set Name and Main Class:**
   * **Name:** Enter the name of the class you are testing (e.g., `TitleSearch` or `LoginPanel`).
   * **Build and run (JDK):** Select **Java 25** (or higher) from the dropdown.
   * **Main class:** Type or browse for `TitleSearch` (or `LoginPanel` for your second configuration).
4. **Add JavaFX VM Options:**
   To allow the JavaFX window to launch properly, you must link your local JavaFX library:
   * Click **Modify options** (usually in blue text on the right) and check **Add VM options**.
   * In the new **VM options** field that appears, paste the following line, replacing `/path/to/javafx-sdk/lib` with the actual path to the `lib` folder inside your downloaded JavaFX directory:
     ```text
     --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
     ```
     *(Tip: On Windows, use quotes if your path contains spaces, e.g., `--module-path "C:\Program Files\Java\javafx-sdk\lib"`).*
5. **Save and Run:**
   Click **Apply** and **OK**. You can now switch between `TitleSearch` and `LoginPanel` using the dropdown menu in the top-right toolbar and click the green **Run** button to launch the respective window.
