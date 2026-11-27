# Практическая работа №7

Интерфейсы, полиморфизм и замена условной логики в Java. Вариант 26.

Расчёт стоимости доставки на Java через Strategy и Factory. Вариант 26 добавляет постамат LOCKER за 200 руб. и метод addLockerCost.

## Сборка и запуск

Требуется JDK 21 или новее. Проект использует стандартную библиотеку Java.

macOS и Linux

```bash
./run_selfcheck.sh
./run_selfcheck.sh --data
./run_selfcheck.sh --interactive
```

Windows

```bat
run_selfcheck.bat
run_selfcheck.bat --data
run_selfcheck.bat --interactive
```

При запуске без параметров выполняются 22 проверки Java, затем сценарии из CSV.
Параметр `--data` запускает только CSV-сценарии, `--interactive` открывает консольный режим.
Главный класс — `ru.edu.pr07.SelfCheck`.
В случае проваленной проверки процесс завершается с кодом 1.

## Пример интерактивного ввода

```text
LOCKER 100 99 30000
EXPRESS 5 15 3000
STANDARD 12 4.5 12000
exit
```

## Контрольные данные

Каждая строка CSV содержит тип доставки, расстояние, вес, сумму заказа и ожидаемый результат. Сценарии LOCKER проверяют цену 200 руб. на разных входных данных. SelfCheck проверяет addLockerCost отдельно в сценариях 21 и 22.

## Материалы к работе

- [Отчёт](REPORT%2010.docx)
- [Описание решений](DECISIONS.md)
- [Диаграмма действий](diagrams/activity.png)
- [Диаграмма классов](diagrams/class.png)
