---

reference: https://www.figma.com/design/f9Twyw5su5bWWkRwx1Potz/journalapp?node-id=54-320&m=dev
target: dev.ayanw.journalapp/JournalEntryInput.kt

---

Create a JournalEntryInput composable. the emoji button to the left is the mood picker. The button on the right is the submit button.

MoodPicker:

 - should open a multiple select dropdown on click (max two)
 - the MoodPicker should be its own composable
 - by default, it should show a greyed out version of one of the mood twemojis (picked randomly on page load)
 - once a mood is picked, it should show the first of the selected mood twemojis (not greyed out)

Submit Button:

 - IconButton with the arrow rotated upwards
 - background is transparent by default, only take the accent color once the TextField has at least 1 chaaracter


for now just store the information in runtime, Room will be implemented later. Add the component to the bottom of MainActivity.
