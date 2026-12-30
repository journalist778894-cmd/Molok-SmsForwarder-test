# Molok test build (not for commercial or financial use)

This is a modified copy of pppscn/SmsForwarder, made only to test the Molok SMS ingest signature on a test server.

- The original license (BSD-2-Clause, see LICENSE) still applies. Copyright notice and license text are kept.
- The upstream README states that code and APKs are for testing and study only, with no commercial use, and no guarantee of legality, accuracy or completeness.
- This build must not be used to forward real money transactions to a live system. Any other use needs written permission from the owner of the Molok system and a legal review.
- Changes:
  - app/src/main/kotlin/cn/ppps/forwarder/utils/sender/MolokSign.kt (new): Molok signature helper.
  - app/src/main/kotlin/cn/ppps/forwarder/utils/sender/WebhookUtils.kt: Molok placeholders only, active only when a Secret is set and the template contains [molok_sig].
  - app/build.gradle: debug build only gets applicationIdSuffix ".molok.test", so it installs beside the original app.
  - .github/workflows/Molok_Test_Debug_APK.yml (new): manual debug build with a throwaway test keystore.
- Upstream receiving rules, sender filters, SIM handling and transfer logic are not changed.
