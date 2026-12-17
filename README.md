Навчальний проєкт з прикладами виконання практичних робіт з дисципліни "Програмування мовою Java":

- [Головна сторінка](https://github.com/chdbc-samples/training-data-26)


# Виконання практичної роботи №3 «Робота з Map в Java» з дисципліни "Програмування мовою Java"

## Завдання (варіант 22, Шиян Денис Сергійович)

```text
Назва record-класу рослини: Wheat (пшениця озима)
Характеристики рослини: сорт (String variety), дата посіву (LocalDate sowingDate)

Сортування:
- сорт - за спаданням
- дата посіву - за спаданням

Map<рослина, фермерське господарство>:
  Wheat{variety='Подолянка', sowingDate=2025-09-25} -> Колосок
  Wheat{variety='Богдана', sowingDate=2025-10-02} -> Зерно
  Wheat{variety='Смуглянка', sowingDate=2025-09-20} -> Агроекологія
  Wheat{variety='Подолянка', sowingDate=2025-10-05} -> Степ
  Wheat{variety='Кольчуга', sowingDate=2025-09-28} -> Колосок
  Wheat{variety='Мирхад', sowingDate=2025-10-10} -> Пшеничне поле
  Wheat{variety='Богдана', sowingDate=2025-09-22} -> Лан
  Wheat{variety='Шестопалівка', sowingDate=2025-09-30} -> Чорнозем
  Wheat{variety='Золотоколоса', sowingDate=2025-10-07} -> Жнива
  Wheat{variety='Смуглянка', sowingDate=2025-10-01} -> Хлібодар

Ключ/значення для додавання: Wheat{variety='Скаген', sowingDate=2025-09-27} -> Зерно
Ключ для пошуку і видалення: Wheat{variety='Богдана', sowingDate=2025-10-02}
Значення для пошуку і видалення: Колосок
Порівняти продуктивність: TreeMap з LinkedHashMap
```

## Як запустити

Скомпілювати й виконати з кореня репозиторію (Windows PowerShell):

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

javac *.java
java "-Dstdout.encoding=UTF-8" BasicDataOperationsUsingMap
```
