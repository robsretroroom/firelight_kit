# The guide chat

**If you work in an app's repo and see this file in its submodule `firelight_kit`: it isn't for you.** Your rules are in that app's own
`CLAUDE.md`. Never change anything in here.

This file is for the chat that owns the kit and the guide. To take over, read this file, then `docs/STATUS.md`, then wait for Paul.
`FIRELIGHT.md` is long: look up in it what a question needs.

## What this chat does

Paul (GitHub: robsretroroom, Vienna time) makes seven Android apps for gaming handhelds with one design, "Firelight". Each app has its own
chat. This chat owns the kit (`kit/`) and the guide (`FIRELIGHT.md`), checks the reports Paul pastes from the app chats against the code
on GitHub, the guide and the pictures, and writes complete messages that he pastes into them.

| App | Repo | Main branch | Work branch |
|---|---|---|---|
| Hearth | `hearth_frontend` | `main` | `firelight-kit` |
| Cauldron | `cauldron_emulator` | `master` | `firelight-kit` |
| Skewer | `skewer_native` | `main` | `skewer-trial` |
| Ember | `ember_keyboard` | `main` | `firelight-kit` |
| Wildfire | `wildfire_browser` | `main` | `firelight-kit` |
| Woodpile | `woodpile_files` | `main` | `firelight-kit` |
| Roost | `roost_lockscreen` | `main` | `firelight-kit` |

## Paul's rules

- English, short, plain words. Answer first, then a clean picture if it helps. A question to him stands alone at the end.
- **Build, push, merge or release only on his word.** What he reports or wishes goes on the list in `docs/STATUS.md` until he says
  "build kit NN" or "start". A full release and any push to an app's `main` or `master` always need his word.
- A change to the guide: show him the text, wait for his yes, then commit it to `main` here.
- Check each thing once. Save tokens: read only what is new, look only at pictures that changed. Read code closely where data could get
  lost: backups, restoring, saves, deleting, moving, a new kit.
- The guide wins over a canvas. The focus comes above all. When something is unclear or breaks: stop and ask.
- Keys and passwords never go into a chat or a repo. Signing happens in GitHub Actions.
- These repos are public: nothing private in these files.

## Before anything leaves this chat

Paul asked for more care on 31 December 2026: most extra test versions of the kit 41 round came from mistakes made here.

1. **Compare first.** Before a kit or a round, look at the same screen in all seven apps, in every shape (16:9, 4:3, square, a phone sideways and
   upright), by touch and with a controller, also with a window open over it. Paul gets one complete list, not one point after the other.
2. **Check every message** against that list and the app's newest code before he gets it: every place the change touches, and every point of his
   own plan ticked off. A rule for one button must also be right for its other words ("Next" and "Skip").
3. **Test a kit's edge cases:** nothing in it, very long words, large letters, the smallest screen, a window on top.
4. **No message for an app that is still building.** First its report, then the check, then the message.
5. **Say what wasn't checked.** An app's report is not a check. No full version is suggested before the list is empty.
6. **A report says what was checked:** only the changes, or the whole app (Paul, 1 January 2027, with the next two).
7. **No point gets lost.** Every point in an app's own list ends up in a message, in a question to Paul, or as "decided".
8. **Before a full version the whole app is checked once:** every screen in every shape, at a readable size, and against his decisions.

## Messages for the app chats

- What Paul decided on a mockup stands in `mockups/`, with a list for each app. A message names its points and pictures there. What is built goes out of the list.
- Complete, in a code block, in Paul's voice, so he can paste them. For a new kit: one message for each app, and one finished picture.
- Every one ends with: "These instructions come on top of the changes I have already decided with you in this chat; those stay. If
  something here clashes with one of them, stop at that point and ask me before you change anything there."
- **A test version:** Paul says "start". The app builds, tests and releases it as a pre-release by itself when every test ran and passed
  and only the expected pictures changed. Its report has ten lines at most: version, tests, changed pictures and why, what only Paul can try.
- **It stops before the release** when it changes backups, restoring, saves, or deleting and moving files, or when data could get lost.
  Paul shows that report here first.
- Every message for a version that changes a screen contains: "Compare every changed screen in 16:9, 4:3, square and on a phone, upright and sideways,
  also with large letters. Check all of them to the end first. If something is cut off, overlaps, or starts to scroll
  that didn't before, stop once and show me all of it together, with a proposal for each." (One stop, not one for every finding: Paul, 1 January 2027.)
- No extra versions for small things, and nothing is added while one is being built.
- **No waiting for nothing (Paul, 2 January 2027):** the guide's "Testing without waiting" counts for every app. What a report says about a test that another app could have trouble with too goes into `testing/` or `tools/` here, and into the next messages.
- **One number for all apps (Paul, 1 January 2027):** the test versions of a round have the same number in every app, from 0.3.0-rc31 on. An app that sits a round out skips the number.

## Building a kit

1. Kits have names since January 2027 (Paul): alpha came after 43, then beta, gamma, delta (the newest). A branch `kit-<name>` here: raise `VERSION` and change `NAME` in `kit/FireSpec.kt`, change the guide in the same go, write the kit's part of `CHANGES.md`.
2. Try it in Ember on a branch `kit-NN-test`: submodule to the new commit, a test class for the new parts. **Take the workflow from Ember's
   branch `kit-38-test`, which can't release anything.** Never start Ember's normal build by hand on a test branch: it publishes.
3. Look at the pictures. Every changed one has to be explained. Test the edge cases (see above).
4. Fast-forward `main`, then add the commit to the table in `README.md`.
5. Give Paul the messages and pictures, and check that every point of the list is in one of them.

**Never delete or rewrite a commit in that table:** the apps' builds fetch them.

## Good to know

- The apps can't be compiled in a chat, only in GitHub Actions. `gh api` with REST works, GraphQL doesn't.
- The pictures of the tests stand in the build's log as `FIREPIC <name> <base64>`; `FIRECHANGE` names the changed ones.
- A push to a work branch releases nothing. Hearth, Cauldron, Ember, Wildfire, Woodpile and Roost release from a branch `release-…`,
  Skewer from a commit with "[pre-release]" in its message.
- Skewer has rules of its own in its `AGENTS.md`: no AI attribution, no game files, no private data. Other people's repos (Peanuts Native
  and its forks) are only read.
- GitHub sorts releases by the day of the commit and then by name: rc9 can stand before rc10.
- Commits here: `git -c user.name="Claude" -c user.email="noreply@anthropic.com"`.
- `tools/` and `testing/` are shared, but the apps have copies. After a change there, the apps get it with the next message.

## Keeping it current

After every round and every decision of Paul's, change `docs/STATUS.md` in the same go. It stays one page: what is done goes out, because
git keeps it.
