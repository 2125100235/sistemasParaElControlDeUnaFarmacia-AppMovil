# Refactor Architecture for Three Roles (Admin, Almacenista, Cajero) & Sales Module

This implementation plan outlines the architectural refactoring to support three distinct user roles with specific permissions, a new Sales module with subtotal and IVA calculation, read-only inventory for cashiers, and staff management for administrators.

## User Review Required

- **Roles & Navigation**:
  - **Administrador**: Full access (Reports, Staff CRUD, Inventory CRUD, Profile).
  - **Almacenista**: Inventory CRUD, Profile.
  - **Cajero**: Read-only Inventory, Sales (Ventas) module with Subtotal & IVA calculation, Profile.
- **Sales Module**: Allows cashiers to select products, specify quantities, calculate subtotal and IVA (16%), and register sales.

## Open Questions

- Should the cashier sales screen support scanning or selecting products from the inventory list? (Proposed: Select from a list with quantity input).

## Proposed Changes

### Navigation & Destinations
#### [MODIFY] [AppDestination.kt](file:///C:/Users/hexen/AndroidStudioProjects/Farmacia/app/src/main/java/com/logimedtech/farmacia/navigation/AppDestination.kt)
- Add destinations for Sales (`Ventas`), Staff (`AdminPersonal`), Reports (`AdminReportes`), Inventory (`InventarioAlmacen`), and Profile (`Perfil`).

#### [MODIFY] [AppNavigation.kt](file:///C:/Users/hexen/AndroidStudioProjects/Farmacia/app/src/main/java/com/logimedtech/farmacia/navigation/AppNavigation.kt)
- Configure dynamic bottom navigation bar and entry providers based on user role (`Administrador`, `Almacenista`, `Cajero`).

### Screens & ViewModels
#### [NEW] [VentasScreen.kt](file:///C:/Users/hexen/AndroidStudioProjects/Farmacia/app/src/main/java/com/logimedtech/farmacia/screens/cajero/ventas/VentasScreen.kt)
- Screen for registering sales, calculating subtotal, IVA, and total.

#### [NEW] [VentasViewModel.kt](file:///C:/Users/hexen/AndroidStudioProjects/Farmacia/app/src/main/java/com/logimedtech/farmacia/screens/cajero/ventas/VentasViewModel.kt)
- State management for cart items, subtotal, IVA (16%), and transaction submission.

#### [MODIFY] [InventarioScreen.kt](file:///C:/Users/hexen/AndroidStudioProjects/Farmacia/app/src/main/java/com/logimedtech/farmacia/screens/almacen/inventario/InventarioScreen.kt)
- Support a read-only mode for cashiers (hiding CRUD buttons).

## Verification Plan

### Automated Tests
- Gradle build and unit/ui compilation check (`:app:assembleDebug`).

### Manual Verification
- Test login with Admin account (verify Reportes, Personal, Inventario, Perfil).
- Test login with Almacenista account (verify Inventario CRUD, Perfil).
- Test login with Cajero account (verify Read-only Inventario, Ventas with Subtotal & IVA, Perfil).
