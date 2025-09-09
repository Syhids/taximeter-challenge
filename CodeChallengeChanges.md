# About the tests
Connect a test device (with animations disabled, just in case) and run them using `./gradlew clean app:testDebugUnitTest app:connectedDebugAndroidTest`  

Did **unit testing** on TariffCalculator, and also on some formatters for correct distance and time output.  
Did **integration testing** on the price configuration repository `PriceConfigurationRepositoryTest.kt`, to test correct caching behavior, and also to prepare for future api additions (luggage price coming from server)  
Did **E2E testing** on `TaximeterScreenAndroidTest.kt`. (not really E2E because when injecting mocked http responses, it wasn't working as expected and I had to use a fake object instead)  

Mockito was used on `PriceConfigurationRepositoryTest.kt` for some special cases (testing correct caching behavior). I avoid overusing mocking libraries because they do weird things internally resulting in messy bugs.

# About the extensibility
Adding a new supplement is plain simple thanks to exhaustive when expressions: just add a new enum value on SupplementType and fix some compilation errors.

# Future improvements
- Replace Koin for Hilt to address testing issues. Looks like nowadays Hilt is the recommended way to do DI.
- Implement connection error feedback when retrieving the price configuration.
- Implement cache time expiration, so the app doesn't use stale data if it's been a long time since the last fetch.

# List of changes I made to this project and the reasons
- Removing Gson so we don't have redundant dependencies (We'll use kotlinx.serialization from now on).
- Using version catalog to declare dependencies, so we can manage versions in a single place.
- Adding a Service Locator (Koin) to build dependencies as make testing easier.
- Fare calculation and presentation logic are now separated. Calculation is now done in cents (int) instead of in euros (Double) to avoid possible floating point error compounding. Presentation is now formatted correctly using proper Locale formatting + Euro as currency.
- TariffCalculator didn't follow SRP because it was calculating the tariff and also preloading data.
- For the Tariff calculator I used an algorithm from the Android SDK, to calculate distance between two locations.
- Compose previews should specify the application's theme, so that they look similar to the real app.
- I put the start ride button at the bottom of the screen using the bottomBar slot of a Scaffold, so if the screen is too small (or the screen info keeps growing in the future with more features), the button is still visible.
- Checked release build so it works as expected: code minified, and proper release configuration. Future steps: reading release keys from environment var.
- Added .editorconfig so everyone in the team follows the same code convention rules.
- Luggage price can be retrieved in the future from the price configuration. It's optional.
- HttpUrlConnection is replaced by OkHttp to fix an error when running instrumented tests, caused by MockWebServer. Also this http client will be useful to implement network error handling, connection retries, etc.