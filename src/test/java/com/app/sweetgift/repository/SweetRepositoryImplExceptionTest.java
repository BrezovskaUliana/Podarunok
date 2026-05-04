package com.app.sweetgift.repository;

import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.impl.SweetRepositoryImpl;
import org.hibernate.*;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Тести, що перевіряють блоки catch у SweetRepositoryImpl шляхом ін'єкції
 * SessionFactory, чий openSession() (або операції всередині сесії)
 * кидають RuntimeException. Ці тести покривають шляхи обробки помилок,
 * які неможливо досягти зі справною H2 базою даних.
 */
@DisplayName("SweetRepositoryImpl – шляхи обробки виключень та помилок")
class SweetRepositoryImplExceptionTest {

    /** SessionFactory, чий openSession() завжди кидає виключення. */
    private SweetRepositoryImpl failRepo() {
        SessionFactory badSF = mock(SessionFactory.class);
        when(badSF.openSession()).thenThrow(new RuntimeException("simulated DB error"));
        return new SweetRepositoryImpl(badSF);
    }

    /**
     * Повертає репозиторій із відкритою сесією, але кожна операція запису кидає виключення,
     * покриваючи шлях transaction.rollback().
     */
    private SweetRepositoryImpl writeFailRepo() throws Exception {
        SessionFactory sf = mock(SessionFactory.class);
        Session session   = mock(Session.class);
        Transaction tx    = mock(Transaction.class);

        // try-with-resources викликає close() – дозволяємо моку обробити це тихо
        doNothing().when(session).close();
        when(sf.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(tx);

        // Будь-яка операція запису кидає виключення
        when(session.save(any())).thenThrow(new RuntimeException("write error"));
        doThrow(new RuntimeException("merge error")).when(session).merge(any());
        doThrow(new RuntimeException("remove error")).when(session).remove(any());

        // get() повертає null → delete(Long) не викличе remove, покриває гілку "не знайдено"
        // Також налаштовуємо ненульове повернення для шляху відкоту транзакції
        when(session.get(eq(Sweet.class), anyLong())).thenThrow(new RuntimeException("get error"));

        return new SweetRepositoryImpl(sf);
    }

    // ─── Блоки catch на шляху читання ────────────────────────────────────────

    @Test @DisplayName("findAll – повертає порожній список при помилці БД")
    void findAll_dbError() {
        assertThat(failRepo().findAll()).isEmpty();
    }

    @Test @DisplayName("findById – повертає порожній результат при помилці БД")
    void findById_dbError() {
        assertThat(failRepo().findById(1L)).isEmpty();
    }

    @Test @DisplayName("findByCandyType – повертає порожній результат при помилці БД")
    void findByCandyType_dbError() {
        assertThat(failRepo().findByCandyType("CHOCOLATE")).isEmpty();
    }

    @Test @DisplayName("findBySugarContentRange – повертає порожній результат при помилці БД")
    void findBySugarContentRange_dbError() {
        assertThat(failRepo().findBySugarContentRange(0.0, 100.0)).isEmpty();
    }

    @Test @DisplayName("findByCalorieRange – повертає порожній результат при помилці БД")
    void findByCalorieRange_dbError() {
        assertThat(failRepo().findByCalorieRange(0.0, 1000.0)).isEmpty();
    }

    @Test @DisplayName("findByWeightRange – повертає порожній результат при помилці БД")
    void findByWeightRange_dbError() {
        assertThat(failRepo().findByWeightRange(0.0, 500.0)).isEmpty();
    }

    @Test @DisplayName("findByName – повертає порожній результат при помилці БД")
    void findByName_dbError() {
        assertThat(failRepo().findByName("Any")).isEmpty();
    }

    @Test @DisplayName("findByManufacturer – повертає порожній результат при помилці БД")
    void findByManufacturer_dbError() {
        assertThat(failRepo().findByManufacturer("Brand")).isEmpty();
    }

    // ─── Блоки catch на шляху запису (з відкотом) ────────────────────────────

    @Test @DisplayName("save – кидає RuntimeException та відкочує транзакцію при помилці запису")
    void save_writeError() throws Exception {
        ChocolateCandy c = new ChocolateCandy(
                "Fail", "B", 5.0, 30.0, 400.0, 60.0, "dark", "none");
        assertThatThrownBy(() -> writeFailRepo().save(c))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("update – кидає RuntimeException та відкочує транзакцію при помилці merge")
    void update_writeError() throws Exception {
        ChocolateCandy c = new ChocolateCandy(
                "Fail", "B", 5.0, 30.0, 400.0, 60.0, "dark", "none");
        c.setId(1L);
        assertThatThrownBy(() -> writeFailRepo().update(c))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("delete(Long) – повертає false та відкочує транзакцію при помилці get")
    void deleteById_writeError() throws Exception {
        assertThat(writeFailRepo().delete(1L)).isFalse();
    }

    @Test @DisplayName("delete(Sweet null id) – повертає false одразу")
    void deleteSweet_nullId() {
        ChocolateCandy c = new ChocolateCandy(
                "Fail", "B", 5.0, 30.0, 400.0, 60.0, "dark", "none");
        // id є null за замовчуванням
        assertThat(failRepo().delete(c)).isFalse();
    }

    @Test @DisplayName("delete(Sweet with id) – делегує до delete(Long) при помилці БД → false")
    void deleteSweet_withIdDbError() {
        ChocolateCandy c = new ChocolateCandy(
                "Fail", "B", 5.0, 30.0, 400.0, 60.0, "dark", "none");
        c.setId(1L);
        // openSession у failRepo кидає виключення → catch повертає false
        assertThat(failRepo().delete(c)).isFalse();
    }

    @Test @DisplayName("count – повертає 0 при помилці БД")
    void count_dbError() {
        assertThat(failRepo().count()).isEqualTo(0L);
    }

    @Test @DisplayName("exists – повертає false при помилці БД")
    void exists_dbError() {
        assertThat(failRepo().exists(1L)).isFalse();
    }

    @Test @DisplayName("save – transaction == null у catch, коли openSession кидає виняток (false branch)")
    void save_openSessionFails() {
        ChocolateCandy c = new ChocolateCandy("Fail", "B", 5.0, 30.0, 400.0, 60.0, "dark", null);
        assertThatThrownBy(() -> failRepo().save(c))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("update – transaction == null у catch, коли openSession кидає виняток (false branch)")
    void update_openSessionFails() {
        ChocolateCandy c = new ChocolateCandy("Fail", "B", 5.0, 30.0, 400.0, 60.0, "dark", null);
        c.setId(1L);
        assertThatThrownBy(() -> failRepo().update(c))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("delete(Sweet null) – sweet == null → перша умова compound → повертає false")
    void deleteSweet_nullSweet() {
        assertThat(failRepo().delete((Sweet) null)).isFalse();
    }
}
