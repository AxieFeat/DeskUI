# Practice progress / Прогресс раунда

Same 456 × 472 JavaFX scene, after two of eight answers. Both answers count toward completion,
and the second choice has keyboard focus. Left: original detailed indicator. Right: compact
indicator with the keyboard focus ring. The narrow layout is a fixture, not a mockup.

Одна сцена JavaFX после двух ответов из восьми. Слева — исходный подробный индикатор,
справа — компактный; рамка показывает, что фокус клавиатуры на втором варианте.

| | Before / До | After / После |
|---|---|---|
| Kids · Light | ![Detailed light](light-before.png) | ![Compact light](light-after.png) |
| Kids · Dark | ![Detailed dark](dark-before.png) | ![Compact dark](dark-after.png) |

To regenerate the current screenshots with a display available:

```sh
bash gradlew :deskui-demo:test --tests 'desk.ui.demo.PracticeControlsTest' --rerun-tasks -DscreenshotsDir="$PWD/build/practice-screenshots"
```

The test also captures Studio Light/Dark and checks the rendered focus ring's contrast and geometry.
