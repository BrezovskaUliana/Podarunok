package com.app.sweetgift.repository;

import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.impl.GiftRepositoryImpl;
import org.hibernate.*;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Тестує блоки catch у GiftRepositoryImpl через замоканий SessionFactory.
 */
@DisplayName("GiftRepositoryImpl – шляхи обробки виключень та помилок")
class GiftRepositoryImplExceptionTest {

    private GiftRepositoryImpl failRepo() {
        SessionFactory badSF = mock(SessionFactory.class);
        when(badSF.openSession()).thenThrow(new RuntimeException("simulated DB error"));
        return new GiftRepositoryImpl(badSF);
    }

    private GiftRepositoryImpl writeFailRepo() throws Exception {
        SessionFactory sf = mock(SessionFactory.class);
        Session session   = mock(Session.class);
        Transaction tx    = mock(Transaction.class);

        doNothing().when(session).close();
        when(sf.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(tx);

        when(session.save(any())).thenThrow(new RuntimeException("write error"));
        doThrow(new RuntimeException("merge error")).when(session).merge(any());
        doThrow(new RuntimeException("remove error")).when(session).remove(any());
        when(session.get(eq(Gift.class), anyLong())).thenThrow(new RuntimeException("get error"));

        return new GiftRepositoryImpl(sf);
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

    @Test @DisplayName("findByName – повертає порожній результат при помилці БД")
    void findByName_dbError() {
        assertThat(failRepo().findByName("Any")).isEmpty();
    }

    @Test @DisplayName("findGiftWithSweets – повертає порожній результат при помилці БД")
    void findGiftWithSweets_dbError() {
        assertThat(failRepo().findGiftWithSweets(1L)).isEmpty();
    }

    @Test @DisplayName("getGiftSweets – повертає порожній результат при помилці БД")
    void getGiftSweets_dbError() {
        assertThat(failRepo().getGiftSweets(1L)).isEmpty();
    }

    @Test @DisplayName("count – повертає 0 при помилці БД")
    void count_dbError() {
        assertThat(failRepo().count()).isEqualTo(0L);
    }

    @Test @DisplayName("exists – повертає false при помилці БД")
    void exists_dbError() {
        assertThat(failRepo().exists(1L)).isFalse();
    }

    @Test @DisplayName("addSweetToGift – повертає false при помилці БД")
    void addSweetToGift_dbError() {
        assertThat(failRepo().addSweetToGift(1L, 1L)).isFalse();
    }

    @Test @DisplayName("removeSweetFromGift – повертає false при помилці БД")
    void removeSweetFromGift_dbError() {
        assertThat(failRepo().removeSweetFromGift(1L, 1L)).isFalse();
    }

    @Test @DisplayName("clearGiftSweets – повертає false при помилці БД")
    void clearGiftSweets_dbError() {
        assertThat(failRepo().clearGiftSweets(1L)).isFalse();
    }

    // ─── Блоки catch на шляху запису ─────────────────────────────────────────

    @Test @DisplayName("save – кидає RuntimeException при помилці запису")
    void save_writeError() throws Exception {
        Gift g = new Gift(); g.setGiftName("Fail"); g.setMaxWeight(100.0);
        assertThatThrownBy(() -> writeFailRepo().save(g))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("update – кидає RuntimeException при помилці merge")
    void update_writeError() throws Exception {
        Gift g = new Gift(); g.setGiftName("Fail"); g.setMaxWeight(100.0); g.setId(1L);
        assertThatThrownBy(() -> writeFailRepo().update(g))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("delete(Long) – повертає false та відкочує транзакцію при помилці get")
    void deleteById_getError() throws Exception {
        assertThat(writeFailRepo().delete(1L)).isFalse();
    }

    @Test @DisplayName("delete(Gift null id) – повертає false одразу")
    void deleteGift_nullId() {
        Gift g = new Gift(); g.setGiftName("Fail"); g.setMaxWeight(100.0);
        // id є null
        assertThat(failRepo().delete(g)).isFalse();
    }

    @Test @DisplayName("save – transaction == null у catch, коли openSession кидає виняток (false branch)")
    void save_openSessionFails() {
        Gift g = new Gift(); g.setGiftName("Fail"); g.setMaxWeight(100.0);
        assertThatThrownBy(() -> failRepo().save(g))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("update – transaction == null у catch, коли openSession кидає виняток (false branch)")
    void update_openSessionFails() {
        Gift g = new Gift(); g.setGiftName("Fail"); g.setMaxWeight(100.0); g.setId(1L);
        assertThatThrownBy(() -> failRepo().update(g))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("delete(Gift null) – gift == null → перша умова compound → повертає false")
    void deleteGift_nullGift() {
        assertThat(failRepo().delete((Gift) null)).isFalse();
    }
}
