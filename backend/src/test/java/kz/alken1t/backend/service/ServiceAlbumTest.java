package kz.alken1t.backend.service;


import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.repository.RepositoryAlbum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
public class ServiceAlbumTest {

    @InjectMocks
    private ServiceAlbum serviceAlbum;

    @Mock
    private RepositoryAlbum repositoryAlbum;

    @Test
    public void testFindById() {
        Albums album = new Albums("Фонк","test", LocalDate.now());

        Mockito.when(repositoryAlbum.findById(Mockito.anyLong())).thenReturn(Optional.of(album));

        Assertions.assertEquals(album.getTitle(), serviceAlbum.findById(Mockito.anyLong()).getTitle());

    }

}
