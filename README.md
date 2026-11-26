# BaismCw3 — zadanie 3

Minimalna aplikacja Android w Kotlinie z interfejsem Jetpack Compose i Rick and Morty API.

## Obsługa

1. **Pobierz wszystkie postaci** — wykonuje `GET /api/character?page=…`, przechodzi przez wszystkie strony odpowiedzi i wyświetla pełną listę w `LazyColumn`.
2. Wpisz dodatnie ID (np. `1` lub `2`) i wybierz **Pobierz postać po ID** — wykonuje `GET /api/character/{id}` i wyświetla dane wskazanej postaci.

Karty pokazują ID, nazwę, status, gatunek, płeć, pochodzenie, lokalizację i liczbę odcinków. Aplikacja obsługuje stan ładowania, błędne ID, odpowiedź 404 i błędy połączenia. Dane opisowe z API pozostają w języku oryginalnym.

Klient używa `HttpURLConnection` i `org.json`. Żądania działają w korutynach na `Dispatchers.IO`, poza głównym wątkiem. Lista pobiera wszystkie strony, więc jej załadowanie może potrwać chwilę. Obrót ekranu anuluje bieżące zadanie; dane można pobrać ponownie przyciskiem.

## Uruchomienie

Otwórz projekt w Android Studio, zsynchronizuj Gradle i uruchom moduł `app` na emulatorze lub urządzeniu z Androidem 7.0 (API 24) lub nowszym. Potrzebny jest internet. Projekt używa SDK 36.1 oraz JDK obsługiwanego przez AGP 9.1.1 (np. JBR dołączonego do Android Studio).

Windows: `gradlew.bat assembleDebug testDebugUnitTest lintDebug`.

Dokumentacja API: https://rickandmortyapi.com/documentation/

Testy UI: `gradlew.bat connectedDebugAndroidTest` (wymagany emulator lub urządzenie i dostęp do internetu; testy obejmują walidację ID oraz rzeczywiste pobranie listy i postaci).
API może zwrócić HTTP 429 (limit żądań); wówczas aplikacja wyświetla komunikat i pozwala ponowić pobieranie. Między stronami listy jest przerwa 1 s. Testy sieciowe UI sprawdzają wyświetlenie danych albo komunikatu błędu i możliwość ponowienia żądania, więc ich sukces nie potwierdza dostępności całego API.
