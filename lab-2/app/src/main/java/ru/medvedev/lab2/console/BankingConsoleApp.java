package ru.medvedev.lab2.console;

import ru.medvedev.lab2.application.contract.dto.AccountDto;
import ru.medvedev.lab2.application.contract.dto.AccountOperationDto;
import ru.medvedev.lab2.application.contract.dto.UserDto;
import ru.medvedev.lab2.application.contract.service.AccountService;
import ru.medvedev.lab2.application.contract.service.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.UUID;

public class BankingConsoleApp {
    private final UserService userService;
    private final AccountService accountService;
    private final Scanner scanner = new Scanner(System.in);

    public BankingConsoleApp(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }

    public void run() {
        printBanner();
        boolean active = true;
        while (active) {
            printSeparator();
            System.out.println("  ГЛАВНОЕ МЕНЮ");
            printSeparator();
            System.out.println("  1. Управление пользователями");
            System.out.println("  2. Управление счётами");
            System.out.println("  0. Выход");
            printSeparator();
            switch (prompt("Выбор")) {
                case "1" -> menuUsers();
                case "2" -> menuAccounts();
                case "0" -> active = false;
                default -> warn("Неизвестный пункт меню.");
            }
        }
        System.out.println("\nДо свидания!\n");
    }

    private void menuUsers() {
        boolean back = false;
        while (!back) {
            printSeparator();
            System.out.println("  ПОЛЬЗОВАТЕЛИ");
            printSeparator();
            System.out.println("  1. Создать пользователя");
            System.out.println("  2. Просмотреть пользователя");
            System.out.println("  3. Добавить в друзья");
            System.out.println("  4. Удалить из друзей");
            System.out.println("  5. Список друзей");
            System.out.println("  0. Назад");
            printSeparator();
            switch (prompt("Выбор")) {
                case "1" -> createUser();
                case "2" -> viewUser();
                case "3" -> addFriend();
                case "4" -> removeFriend();
                case "5" -> listFriends();
                case "0" -> back = true;
                default -> warn("Неизвестный пункт меню.");
            }
        }
    }

    private void createUser() {
        System.out.println("\n  -- Создание пользователя --");
        String id = prompt("  ID (Enter = авто)");
        if (id.isBlank())
            id = UUID.randomUUID().toString();
        String login = prompt("  Логин");
        String fullName = prompt("  Полное имя");
        int age = readInt("  Возраст");
        String gender = prompt("  Пол (M/F)");
        String hair = prompt("  Цвет волос");
        final String finalId = id;
        safeRun(() -> {
            userService.createUser(new UserDto(finalId, login, fullName, age, gender, hair));
            ok("Пользователь создан. ID: " + finalId);
        });
    }

    private void viewUser() {
        System.out.println("\n  -- Просмотр пользователя --");
        String userId = prompt("  ID пользователя");
        safeRun(() -> {
            UserDto u = userService.viewUser(userId);
            System.out.println();
            field("ID", u.id());
            field("Логин", u.login());
            field("Имя", u.fullName());
            field("Возраст", String.valueOf(u.age()));
            field("Пол", u.gender());
            field("Цвет волос", u.hairColor());
        });
    }

    private void addFriend() {
        System.out.println("\n  -- Добавление друга --");
        String userId = prompt("  ID пользователя");
        String friendId = prompt("  ID друга");
        safeRun(() -> {
            userService.addFriend(userId, friendId);
            ok("Друг добавлен.");
        });
    }

    private void removeFriend() {
        System.out.println("\n  -- Удаление друга --");
        String userId = prompt("  ID пользователя");
        String friendId = prompt("  ID друга");
        safeRun(() -> {
            userService.removeFriend(userId, friendId);
            ok("Друг удалён.");
        });
    }

    private void listFriends() {
        System.out.println("\n  -- Список друзей --");
        String userId = prompt("  ID пользователя");
        safeRun(() -> {
            Set<UserDto> friends = userService.listFriends(userId);
            if (friends.isEmpty()) {
                System.out.println("  (список друзей пуст)");
            } else {
                System.out.printf("%n  %-36s  %-20s  %s%n", "ID", "Логин", "Имя");
                System.out.println("  " + "-".repeat(72));
                friends.forEach(f -> System.out.printf("  %-36s  %-20s  %s%n", f.id(), f.login(), f.fullName()));
            }
        });
    }

    private void menuAccounts() {
        boolean back = false;
        while (!back) {
            printSeparator();
            System.out.println("  СЧЕТА");
            printSeparator();
            System.out.println("  1. Открыть счёт");
            System.out.println("  2. Просмотреть баланс");
            System.out.println("  3. Пополнить счёт");
            System.out.println("  4. Снять средства");
            System.out.println("  5. Перевод между счётами");
            System.out.println("  6. История операций");
            System.out.println("  0. Назад");
            printSeparator();
            switch (prompt("Выбор")) {
                case "1" -> createAccount();
                case "2" -> viewAccount();
                case "3" -> deposit();
                case "4" -> withdraw();
                case "5" -> transfer();
                case "6" -> viewHistory();
                case "0" -> back = true;
                default -> warn("Неизвестный пункт меню.");
            }
        }
    }

    private void createAccount() {
        System.out.println("\n  -- Открытие счёта --");
        String ownerId = prompt("  ID владельца");
        String accountId = prompt("  ID счёта (Enter = авто)");
        if (accountId.isBlank())
            accountId = UUID.randomUUID().toString();
        final String finalId = accountId;
        safeRun(() -> {
            accountService.createAccount(ownerId, finalId);
            ok("Счёт открыт. ID: " + finalId);
        });
    }

    private void viewAccount() {
        System.out.println("\n  -- Баланс счёта --");
        String accountId = prompt("  ID счёта");
        safeRun(() -> {
            AccountDto a = accountService.viewAccount(accountId);
            System.out.println();
            field("ID счёта", a.id());
            field("Баланс", a.balance().toPlainString() + " руб.");
            field("Владелец", a.ownerId());
        });
    }

    private void deposit() {
        System.out.println("\n  -- Пополнение счёта --");
        String accountId = prompt("  ID счёта");
        BigDecimal amount = readDecimal("  Сумма");
        safeRun(() -> {
            accountService.deposit(accountId, amount);
            ok("Счёт пополнен на " + amount + " руб.");
        });
    }

    private void withdraw() {
        System.out.println("\n  -- Снятие средств --");
        String accountId = prompt("  ID счёта");
        BigDecimal amount = readDecimal("  Сумма");
        safeRun(() -> {
            accountService.withdraw(accountId, amount);
            ok("Со счёта списано " + amount + " руб.");
        });
    }

    private void transfer() {
        System.out.println("\n  -- Перевод между счётами --");
        System.out.println("  Комиссия: 0% — свой счёт, 3% — другу, 10% — остальным");
        String fromId = prompt("  Со счёта (ID)");
        String toId = prompt("  На счёт  (ID)");
        BigDecimal amount = readDecimal("  Сумма перевода");
        safeRun(() -> {
            String transferId = accountService.transfer(fromId, toId, amount);
            ok("Перевод выполнен. ID операции: " + transferId);
        });
    }

    private void viewHistory() {
        System.out.println("\n  -- История операций --");
        String accountId = prompt("  ID счёта");
        safeRun(() -> {
            List<AccountOperationDto> history = accountService.viewHistory(accountId);
            if (history.isEmpty()) {
                System.out.println("  (история пуста)");
                return;
            }
            System.out.printf("%n  %-12s  %12s  %10s  %12s  %19s%n", "Тип", "Δ баланс", "Комиссия", "Сумма", "Время");
            System.out.println("  " + "-".repeat(74));
            for (AccountOperationDto op : history) {
                System.out.printf("  %-12s  %12s  %10s  %12s  %19s%n", op.type().name(), op.delta().toPlainString(),
                        op.commission().toPlainString(), op.baseAmount().toPlainString(),
                        op.createdAt().toString().replace("T", " ").substring(0, 19));
                if (op.transferId() != null) {
                    System.out.printf("  %s контрагент: %s%n", " ".repeat(12), op.counterAccountId());
                }
            }
        });
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private int readInt(String label) {
        while (true) {
            String raw = prompt(label);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                warn("Введите целое число.");
            }
        }
    }

    private BigDecimal readDecimal(String label) {
        while (true) {
            String raw = prompt(label);
            try {
                return new BigDecimal(raw);
            } catch (NumberFormatException e) {
                warn("Введите корректное числовое значение (например: 100.50).");
            }
        }
    }

    private void safeRun(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            warn(e.getMessage());
        }
    }

    private void ok(String msg) {
        System.out.println("\n  [OK] " + msg);
    }

    private void warn(String msg) {
        System.out.println("\n  [!]  " + msg);
    }

    private void field(String label, String value) {
        System.out.printf("  %-14s %-40s%n", label + ":", value);
    }

    private void printSeparator() {
        System.out.println("  " + "=".repeat(50));
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  ==========================================");
        System.out.println("        Банковская система  —  Lab 2        ");
        System.out.println("  ==========================================");
    }
}
