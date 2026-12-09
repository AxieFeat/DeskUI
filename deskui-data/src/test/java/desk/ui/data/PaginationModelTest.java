package desk.ui.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaginationModelTest {

  @Test
  void paginationModelCalculatesPagesAndClampsNavigation() {
    var model = new PaginationBar.Model(1, 10);
    model.setCount(95);
    assertEquals(10, model.last.get());

    model.go(5);
    assertEquals(5, model.page());

    model.go(999);
    assertEquals(10, model.page());

    model.size.set(25);
    assertEquals(1, model.page(), "Changing page size should reset to page 1");
    assertEquals(4, model.last.get());
  }
}
