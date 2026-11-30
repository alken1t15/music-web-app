package kz.alken1t.backend.service;

import kz.alken1t.backend.repository.RepositoryListeningHistory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceListeningHistoryExportTest {
    private static final LocalDateTime FROM = LocalDateTime.of(2026, 11, 1, 0, 0);
    private static final LocalDateTime UNTIL = FROM.plusDays(2);
    private static final String HEADER = "played_at_utc,track_id,title,device\r\n";

    @Mock private RepositoryListeningHistory history;
    @InjectMocks private ServiceListeningHistory service;

    @Test
    void exportsEmptyPeriodWithHeaderAndClosesCursor() throws IOException {
        var closed = new AtomicBoolean();
        when(history.streamForExport(7L, FROM, UNTIL)).thenReturn(Stream.<RepositoryListeningHistory.ExportRow>empty()
                .onClose(() -> closed.set(true)));
        var output = new StringWriter();

        service.exportCsv(7L, FROM, UNTIL, output);

        assertThat(output.toString()).isEqualTo(HEADER);
        assertThat(closed).isTrue();
    }

    @Test
    void quotesMultilineFieldsAndNeutralizesSpreadsheetFormulas() throws IOException {
        var row = mock(RepositoryListeningHistory.ExportRow.class);
        when(row.getTrackId()).thenReturn(42L);
        when(row.getPlayedAt()).thenReturn(FROM);
        when(row.getTitle()).thenReturn("Song, \"live\"\nsecond line");
        when(row.getDevice()).thenReturn("  @formula");
        when(history.streamForExport(7L, FROM, UNTIL)).thenReturn(Stream.of(row));
        var output = new StringWriter();

        service.exportCsv(7L, FROM, UNTIL, output);

        assertThat(output.toString()).isEqualTo(HEADER
                + "2026-11-01T00:00:00Z,42,\"Song, \"\"live\"\"\nsecond line\",\"'  @formula\"\r\n");
    }

    @Test
    void closesCursorWhenClientDisconnectsWhileWriting() {
        var closed = new AtomicBoolean();
        when(history.streamForExport(7L, FROM, UNTIL)).thenReturn(Stream.<RepositoryListeningHistory.ExportRow>empty()
                .onClose(() -> closed.set(true)));
        var output = new Writer() {
            @Override
            public void write(char[] buffer, int offset, int length) throws IOException {
                throw new IOException("Client disconnected");
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        };

        assertThatThrownBy(() -> service.exportCsv(7L, FROM, UNTIL, output))
                .isInstanceOf(IOException.class).hasMessage("Client disconnected");
        assertThat(closed).isTrue();
    }
}
