package com.grioteproject.platform.content.application;

import com.grioteproject.platform.shared.publication.Viewer;
import com.grioteproject.platform.storage.domain.Upload;

import java.util.List;

public interface AnnouncementService {

    AnnouncementView create(Long authorId, AnnouncementDraft draft, Upload cover);

    AnnouncementView update(Long id, AnnouncementChanges changes, Upload cover);

    /** A draft or an archived announcement goes online; one already online is refused. */
    AnnouncementView publish(Long id);

    AnnouncementView archive(Long id);

    void delete(Long id);

    /** Published announcements are public; the others do not exist for anyone but an admin. */
    AnnouncementView requireVisible(Viewer viewer, Long id);

    List<AnnouncementView> listPublished();

    /** Every status: the back office list. */
    List<AnnouncementView> listAll();
}
