package com.rxhms.hearify.album;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rxhms.hearify.album.business.Album;
import com.rxhms.hearify.album.business.AlbumMapper;
import com.rxhms.hearify.album.business.AlbumService;
import com.rxhms.hearify.album.dto.AlbumDto;
import com.rxhms.hearify.album.dto.AlbumSimplifiedDto;
import com.rxhms.hearify.track.business.Track;
import com.rxhms.hearify.track.business.TrackMapper;
import com.rxhms.hearify.track.dto.TrackDto;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AlbumController.class)
class AlbumControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private AlbumService albumService;
  @MockBean private AlbumMapper albumMapper;
  @MockBean private TrackMapper trackMapper;

  @Test
  void getAllAlbumsSimplified_returnsOk() throws Exception {
    given(albumService.getAllAlbums()).willReturn(List.of(new Album()));
    given(albumMapper.toAlbumSimplifiedDtoList(any()))
        .willReturn(List.of(AlbumSimplifiedDto.builder().id(1).name("Album").build()));

    mockMvc.perform(get("/v1/api/albums")).andExpect(status().isOk());
  }

  @Test
  void getAllAlbumsSimplified_whenServiceFails_throwsInternalServerError() {
    RuntimeException serviceException = new RuntimeException("boom");
    given(albumService.getAllAlbums()).willThrow(serviceException);

    Exception thrown = assertThrows(Exception.class, () -> mockMvc.perform(get("/v1/api/albums")));

    assertThat(NestedExceptionUtils.getRootCause(thrown)).isEqualTo(serviceException);
  }

  @Test
  void getAlbumById_returnsOk() throws Exception {
    given(albumService.getAlbumById(1)).willReturn(new Album());
    given(albumMapper.toAlbumDto(any())).willReturn(AlbumDto.builder().id(1).name("Album").build());

    mockMvc.perform(get("/v1/api/albums/1")).andExpect(status().isOk());
  }

  @Test
  void getAlbumById_whenServiceFails_throwsInternalServerError() {
    RuntimeException serviceException = new RuntimeException("boom");
    given(albumService.getAlbumById(anyInt())).willThrow(serviceException);

    Exception thrown =
        assertThrows(Exception.class, () -> mockMvc.perform(get("/v1/api/albums/1")));

    assertThat(NestedExceptionUtils.getRootCause(thrown)).isEqualTo(serviceException);
  }

  @Test
  void getAlbumTracks_returnsOk() throws Exception {
    given(albumService.getAlbumTracks(1)).willReturn(List.of(new Track()));
    given(trackMapper.toTrackDtoList(any()))
        .willReturn(List.of(TrackDto.builder().id(1).title("Track").build()));

    mockMvc.perform(get("/v1/api/albums/1/tracks")).andExpect(status().isOk());
  }

  @Test
  void getAlbumTracks_whenServiceFails_throwsInternalServerError() {
    RuntimeException serviceException = new RuntimeException("boom");
    given(albumService.getAlbumTracks(anyInt())).willThrow(serviceException);

    Exception thrown =
        assertThrows(Exception.class, () -> mockMvc.perform(get("/v1/api/albums/1/tracks")));

    assertThat(NestedExceptionUtils.getRootCause(thrown)).isEqualTo(serviceException);
  }

  @Test
  void getRandomAlbumsSimplified_returnsOk() throws Exception {
    given(albumService.getRandomAlbums()).willReturn(List.of(new Album()));
    given(albumMapper.toAlbumSimplifiedDtoList(any()))
        .willReturn(List.of(AlbumSimplifiedDto.builder().id(1).name("Album").build()));

    mockMvc.perform(get("/v1/api/albums/random")).andExpect(status().isOk());
  }

  @Test
  void getRandomAlbumsSimplified_whenServiceFails_throwsInternalServerError() {
    RuntimeException serviceException = new RuntimeException("boom");
    given(albumService.getRandomAlbums()).willThrow(serviceException);

    Exception thrown =
        assertThrows(Exception.class, () -> mockMvc.perform(get("/v1/api/albums/random")));

    assertThat(NestedExceptionUtils.getRootCause(thrown)).isEqualTo(serviceException);
  }
}
