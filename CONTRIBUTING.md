# Contributing

Thank you for taking an interest in Supto Clock.

## Before making changes

1. Check existing issues and discussions to avoid duplicate work.
2. Keep changes focused and explain the user-facing impact.
3. Avoid adding unnecessary permissions, network access or third-party dependencies.
4. Never commit signing keys, passwords, tokens or personal data.

## Development checks

Use JDK 17, Gradle 8.9 and the Android SDK. Before submitting a pull request, run:

```bash
gradle testDebugUnitTest lintDebug assembleDebug
```

## Pull requests

- Describe what changed and why.
- Include steps to reproduce or verify the change.
- Mention the Android version and device tested, when relevant.
- Add screenshots for meaningful UI changes.
- Be transparent about anything that has not been tested on a physical device.

By submitting a contribution, you confirm that you have the right to submit it. No contribution is accepted under an open-source license unless the repository owner explicitly states otherwise.
