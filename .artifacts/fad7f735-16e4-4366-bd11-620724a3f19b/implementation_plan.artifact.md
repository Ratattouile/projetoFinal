# Implementation Plan - Anti-Despérdicio App (Wireframes UI Alignment)

Implement and refine all 8 screens of the Anti-Despérdicio app to match the provided wireframes precisely, including bottom navigation with a central scan button, Home/Dashboard, Inventory, Scanner, Add Product, Product Detail, Recipes, Recipe Detail, and Alerts.

## User Review Required

> [!IMPORTANT]
> The app will feature a persistent Bottom Navigation bar with 5 tabs (`Início`, `Inventário`, `[Scan (Center FAB)]`, `Receitas`, `Alertas`) matching the wireframes across all main sections.

## Proposed Changes

### Navigation & Core Layout
#### [MODIFY] [activity_main.xml](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/res/layout/activity_main.xml)
- Implement main container for fragments and bottom navigation view with custom central floating action button for product scanning (`[Scan]`).
- Update `MainActivity.java` to handle fragment switching (Home, Inventário, Receitas, Alertas) and launch Scanner / Add Product activities.

### Home / Dashboard
#### [NEW] [HomeFragment.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/HomeFragment.java)
#### [NEW] [fragment_home.xml](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/res/layout/fragment_home.xml)
- Greeting ("Olá! Utilizador"), notification bell with badge "3", search bar, Frigorífico & Despensa summary cards, "A expirar em breve" list, and suggested recipe card.

### Inventory
#### [NEW] [InventarioFragment.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/InventarioFragment.java)
#### [NEW] [fragment_inventario.xml](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/res/layout/fragment_inventario.xml)
- Tabs for "Frigorífico (14)" and "Despensa (23)", category filter chips, product list with expiry status pills, and "+ Adicionar" floating button.

### Scanner
#### [NEW] [ScannerActivity.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/ScannerActivity.java)
#### [NEW] [activity_scanner.xml](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/res/layout/activity_scanner.xml)
- Camera preview, toggle between "Código de barras" and "Reconhecer imagem", bottom sheet with detected barcode result ("logurto natural · Marca X"), "Continuar", and "Introduzir manualmente".

### Add Product
#### [NEW] [NovoProdutoActivity.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/NovoProdutoActivity.java)
#### [NEW] [activity_novo_produto.xml](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/res/layout/activity_novo_produto.xml)
- Barcode field + "Pesquisar", product name, category dropdown, location toggle ("Frigorífico" / "Despensa"), quantity counter (`- 2 +`), expiry date picker, notification reminder dropdown, "Digitalizar outro", and "Guardar".

### Product Detail
#### [MODIFY] [DetalheProdutoActivity.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/DetalheProdutoActivity.java)
#### [MODIFY] [activity_detalhe_produto.xml](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/res/layout/activity_detalhe_produto.xml) (or create)
- Product image banner, category/location, title, brand/barcode, expiry status card, quantity, added date, "Ver receitas com este produto (4)", "Marcar como consumido", and "Registar como desperdiçado".

### Recipes & Recipe Detail
#### [MODIFY] [ReceitasFragment.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/receitas/ReceitasFragment.java) & `fragment_receitas.xml`
- Header, refresh button, description banner, filter chips, recipe cards.
#### [MODIFY] [DetalheReceitaActivity.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/receitas/DetalheReceitaActivity.java) & `activity_detalhe_receita.xml`
- Recipe image, title, stats, ingredients with status pills, preparation steps, and "Cozinhei esta receita" button with descriptive subtitle.

### Alerts
#### [MODIFY] [AlertasFragment.java](file:///C:/Users/cllpp/AndroidStudioProjects/projetoFinal/app/src/main/java/pt/ubi/di/pdm/projetofinal/alertas/AlertasFragment.java) & `fragment_alertas.xml`
- Title, system notification preview card, recent alerts with urgency dots, and settings section.

## Verification Plan

### Automated Tests
- Gradle build verification: `./gradlew assembleDebug`

### Manual Verification
- Review navigation flow across all 8 screens in the app.
