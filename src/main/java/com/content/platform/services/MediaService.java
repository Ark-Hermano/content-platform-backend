package com.content.platform.services;

import com.content.platform.entity.Media;
import com.content.platform.repository.MediaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import lombok.RequiredArgsConstructor;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class MediaService {

    private final MediaRepository mediaRepository;

    public Media stream(@PathVariable UUID id) {

        Media media = mediaRepository.findById(id).orElseThrow();

        return media;
    }
}
