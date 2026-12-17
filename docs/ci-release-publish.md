# פרסום APK ל־Releases מה־CI

דף `builds.html` מציג APK־ים מ־GitHub Releases. כדי שכל בנייה תופיע שם, הוסיפו ל־`.github/workflows/ci.yml`:

1. תחת `on:` הוסיפו `workflow_dispatch:` לבנייה ידנית לפי ענף.
2. הוסיפו הרשאה:

```yaml
permissions:
  contents: write
```

3. בסוף עבודת ה־android, אחרי `upload-artifact`, הוסיפו:

```yaml
      - name: Publish APK to Releases
        uses: softprops/action-gh-release@v2
        with:
          tag_name: build-${{ github.ref_name }}-${{ github.run_number }}
          name: Build ${{ github.run_number }} (${{ github.ref_name }})
          body: |
            Branch: ${{ github.ref_name }}
            Commit: ${{ github.sha }}

            ${{ github.event.head_commit.message }}
          files: app/build/outputs/apk/debug/app-debug.apk
```

הדף קורא את הענף משורת `Branch:` או מהתגית, ומציג את גוף הגרסה כ"מה השתנה".
