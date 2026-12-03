import { useState } from 'react';
import {
  getAllAnnouncementsForAdmin, createAnnouncement, updateAnnouncement,
  deleteAnnouncement, publishAnnouncement, archiveAnnouncement,
} from '../../../services/announcement.service';
import type { Announcement } from '../../../types/announcement';
import type { AnnouncementFormData } from './types';
import type { ApiError } from '@/types/api';
import {
  Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger,
} from '../../../components/ui/dialog';
import { Plus, Megaphone, Loader2 } from "@/components/icons";
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import AnnouncementsTable from './AnnouncementsTable';
import AnnouncementForm from './AnnouncementForm';
import type { AnnouncementStatus } from '../../../types/announcement';
import {
  AdminPageHeader, AdminStatsCard, AdminTabs, GoldButton, SearchInput,
} from '@/components/admin';

export default function AdminAnnouncements() {
  const [search, setSearch]           = useState('');
  const [statusFilter, setStatusFilter] = useState<'all' | AnnouncementStatus>('all');
  const [openCreate, setOpenCreate]   = useState(false);
  const [openEdit, setOpenEdit]       = useState(false);
  const [selected, setSelected]       = useState<Announcement | null>(null);

  const qc = useQueryClient();

  const { data, isLoading } = useQuery<Announcement[]>({
    queryKey: ['announcements'],
    queryFn: getAllAnnouncementsForAdmin,
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['announcements'] });

  const createMut = useMutation({
    mutationFn: (fd: AnnouncementFormData) => createAnnouncement(fd),
    onSuccess: () => { toast.success('Annonce créée'); invalidate(); setOpenCreate(false); },
    onError: (e: ApiError) => toast.error(e.response?.data?.error ?? 'Erreur lors de la création'),
  });

  const updateMut = useMutation({
    mutationFn: (p: { id: number } & AnnouncementFormData) => updateAnnouncement(p.id, p),
    onSuccess: () => { toast.success('Annonce mise à jour'); invalidate(); setOpenEdit(false); },
    onError: (e: ApiError) => toast.error(e.response?.data?.error ?? 'Erreur lors de la mise à jour'),
  });

  const publishMut = useMutation({ mutationFn: publishAnnouncement,  onSuccess: invalidate });
  const archiveMut = useMutation({ mutationFn: archiveAnnouncement,  onSuccess: invalidate });
  const deleteMut  = useMutation({
    mutationFn: deleteAnnouncement,
    onSuccess: () => { toast.success('Annonce supprimée'); invalidate(); },
  });

  const announcements = (data ?? []).filter(a =>
    (statusFilter === 'all' || a.status === statusFilter) &&
    (!search || a.title.toLowerCase().includes(search.toLowerCase()))
  );

  const count = (s: string) => (data ?? []).filter(a => a.status === s).length;

  return (
    <div>
      <AdminPageHeader
        title="Annonces"
        photo="discussion"
        description="Communiqués et informations à destination des utilisateurs"
        action={
          <Dialog open={openCreate} onOpenChange={setOpenCreate}>
            <DialogTrigger asChild>
              <GoldButton icon={<Plus className="h-4 w-4" />}>Nouvelle annonce</GoldButton>
            </DialogTrigger>
            <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
              <DialogHeader>
                <DialogTitle>Nouvelle annonce</DialogTitle>
                <DialogDescription>Rédigez et configurez votre annonce.</DialogDescription>
              </DialogHeader>
              <AnnouncementForm loading={createMut.isPending} onSubmit={createMut.mutate} onCancel={() => setOpenCreate(false)} />
            </DialogContent>
          </Dialog>
        }
      />

      <div className="grid grid-cols-3 gap-3">
        <AdminStatsCard title="Publiées" value={count('PUBLISHED')} icon={<Megaphone />} onClick={() => setStatusFilter('PUBLISHED')} active={statusFilter === 'PUBLISHED'} />
        <AdminStatsCard title="Brouillons" value={count('DRAFT')} icon={<Megaphone />} onClick={() => setStatusFilter('DRAFT')} active={statusFilter === 'DRAFT'} />
        <AdminStatsCard title="Archivées" value={count('ARCHIVED')} icon={<Megaphone />} onClick={() => setStatusFilter('ARCHIVED')} active={statusFilter === 'ARCHIVED'} />
      </div>

      <div className="mt-3 overflow-hidden rounded-2xl bg-card">
        <div className="flex flex-col gap-2 border-b border-border px-2 sm:px-4 lg:flex-row lg:items-center lg:justify-between">
          <AdminTabs
            id="announcements"
            value={statusFilter}
            onChange={key => setStatusFilter(key as 'all' | AnnouncementStatus)}
            tabs={[
              { key: 'all', label: 'Toutes', count: (data ?? []).length },
              { key: 'PUBLISHED', label: 'Publiées', count: count('PUBLISHED') },
              { key: 'DRAFT', label: 'Brouillons', count: count('DRAFT') },
              { key: 'ARCHIVED', label: 'Archivées', count: count('ARCHIVED') },
            ]}
          />
          <div className="px-2 pb-3 lg:w-80 lg:p-0">
            <SearchInput value={search} onChange={setSearch} placeholder="Rechercher une annonce" />
          </div>
        </div>

        {/* Content */}
        <div className="px-5 py-2">
          {isLoading ? (
            <div className="flex justify-center items-center h-32">
              <Loader2 className="h-6 w-6 animate-spin text-accent" />
            </div>
          ) : (
            <AnnouncementsTable
              data={announcements}
              isLoading={isLoading}
              onPublish={id => publishMut.mutate(id)}
              onArchive={id => archiveMut.mutate(id)}
              onDelete={id => deleteMut.mutate(id)}
              onEdit={a => { setSelected(a); setOpenEdit(true); }}
            />
          )}
        </div>
      </div>

      {/* Edit dialog */}
      <Dialog open={openEdit} onOpenChange={setOpenEdit}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Modifier l'annonce</DialogTitle>
            <DialogDescription>Mettez à jour le contenu et les paramètres.</DialogDescription>
          </DialogHeader>
          {selected && (
            <AnnouncementForm
              initialValues={{
                title: selected.title,
                content: selected.content,
                cover_image_url: selected.cover_image_url,
                is_featured: selected.is_featured,
              }}
              loading={updateMut.isPending}
              onSubmit={data => updateMut.mutate({ id: selected.announcement_id, ...data })}
              onCancel={() => setOpenEdit(false)}
            />
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
