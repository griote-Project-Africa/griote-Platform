import { useState } from 'react';
import { Plus, Edit, Trash2, CheckCircle, XCircle, Archive, FileText, Loader2 } from "@/components/icons";
import {
  Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle,
} from '../../../components/ui/dialog';
import {
  AlertDialog, AlertDialogAction, AlertDialogCancel, AlertDialogContent,
  AlertDialogDescription, AlertDialogFooter, AlertDialogHeader, AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import ArticleForm from './ArticleForm';
import {
  getArticles, approveArticle, rejectArticle, archiveArticle, deleteArticle,
} from '../../../services/article.service';
import type { Article, ArticleStatus } from '../../../types/article';
import {
  AdminPageHeader, AdminEmptyState, AdminTabs, SearchInput, StatusBadge,
  ActionButton, GoldButton,
  AdminTable, AdminTableHeader, AdminTableBody, AdminTableRow,
  AdminTableHead, AdminTableCell,
} from '@/components/admin';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { editorialPhoto } from '@/lib/photos';

type StatusFilter = 'all' | ArticleStatus;

const STATUS_TABS = [
  { key: 'all',       label: 'Tous' },
  { key: 'PENDING',   label: 'En attente' },
  { key: 'PUBLISHED', label: 'Publiés' },
  { key: 'DRAFT',     label: 'Brouillons' },
  { key: 'REJECTED',  label: 'Rejetés' },
  { key: 'ARCHIVED',  label: 'Archivés' },
] as const;

export default function AdminArticles() {
  const [searchTerm, setSearchTerm]     = useState('');
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('all');
  const [isFormOpen, setIsFormOpen]     = useState(false);
  const [selectedArticle, setSelectedArticle] = useState<Article | undefined>(undefined);
  const [deleteTarget, setDeleteTarget] = useState<Article | null>(null);

  const qc = useQueryClient();

  const { data: articles = [], isLoading } = useQuery<Article[]>({
    queryKey: ['articles'],
    queryFn: () => getArticles(),
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['articles'] });

  const approveMut = useMutation({
    mutationFn: approveArticle,
    onSuccess: () => { invalidate(); toast.success('Article approuvé'); },
    onError: () => toast.error("Impossible d'approuver l'article"),
  });

  const rejectMut = useMutation({
    mutationFn: (id: number) => rejectArticle(id),
    onSuccess: () => { invalidate(); toast.success('Article rejeté'); },
    onError: () => toast.error("Impossible de rejeter l'article"),
  });

  const archiveMut = useMutation({
    mutationFn: archiveArticle,
    onSuccess: () => { invalidate(); toast.success('Article archivé'); },
    onError: () => toast.error("Impossible d'archiver l'article"),
  });

  const deleteMut = useMutation({
    mutationFn: deleteArticle,
    onSuccess: () => { invalidate(); toast.success('Article supprimé'); setDeleteTarget(null); },
    onError: () => toast.error("Impossible de supprimer l'article"),
  });

  const filtered = articles.filter(a => {
    const matchSearch =
      !searchTerm.trim() ||
      a.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
      a.subtitle?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      a.author?.first_name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      a.author?.last_name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      a.category?.name.toLowerCase().includes(searchTerm.toLowerCase());
    return matchSearch && (statusFilter === 'all' || a.status === statusFilter);
  });

  const count = (s: string) => s === 'all' ? articles.length : articles.filter(a => a.status === s).length;

  return (
    <div>
      <AdminPageHeader
        title="Articles"
        description="Rédaction et publication du blog de la Fondation"
        photo="writing"
        action={
          <GoldButton
            icon={<Plus />}
            onClick={() => { setSelectedArticle(undefined); setIsFormOpen(true); }}
          >
            Rédiger un article
          </GoldButton>
        }
      />

      <div className="overflow-hidden rounded-2xl bg-card">
        <div className="flex flex-col gap-2 border-b border-border px-2 sm:px-4 lg:flex-row lg:items-center lg:justify-between">
          <AdminTabs id="articles" value={statusFilter} onChange={key => setStatusFilter(key as StatusFilter)} tabs={STATUS_TABS.map(t => ({ key: t.key, label: t.label, count: count(t.key) }))} />
          <div className="px-2 pb-3 lg:w-80 lg:p-0">
            <SearchInput value={searchTerm} onChange={setSearchTerm} placeholder="Titre, auteur, catégorie" />
          </div>
        </div>

        {/* Table */}
        {isLoading ? (
          <div className="flex justify-center items-center h-48">
            <Loader2 className="size-7 animate-spin text-accent" />
          </div>
        ) : !filtered.length ? (
          <AdminEmptyState
            title="Aucun article"
            description="Aucun article ne correspond aux critères."
            icon={<FileText className="h-6 w-6" />}
          />
        ) : (
          <AdminTable>
            <AdminTableHeader>
              <tr>
                <AdminTableHead>Article</AdminTableHead>
                <AdminTableHead className="hidden md:table-cell">Auteur</AdminTableHead>
                <AdminTableHead className="hidden lg:table-cell">Catégorie</AdminTableHead>
                <AdminTableHead className="hidden sm:table-cell">Statut</AdminTableHead>
                <AdminTableHead className="hidden sm:table-cell">Date</AdminTableHead>
                <AdminTableHead className="text-right">Actions</AdminTableHead>
              </tr>
            </AdminTableHeader>
            <AdminTableBody>
              {filtered.map(article => (
                <AdminTableRow key={article.article_id}>
                  <AdminTableCell>
                    <div className="flex items-center gap-3">
                      {article.cover_image_url ? (
                        <img src={article.cover_image_url} alt="" className="hidden h-10 w-14 shrink-0 rounded-lg object-cover sm:block" />
                      ) : (
                        <img src={editorialPhoto(String(article.article_id))} alt="" className="hidden h-10 w-14 shrink-0 rounded-lg bg-secondary object-cover sm:block" />
                      )}
                      <div>
                        <p className="font-medium text-sm text-foreground leading-tight">{article.title}</p>
                        <span className="mt-1.5 inline-block sm:hidden"><StatusBadge status={article.status} /></span>
                        {article.subtitle && (
                          <p className="text-xs text-muted-foreground line-clamp-1 max-w-[18rem]">{article.subtitle}</p>
                        )}
                      </div>
                    </div>
                  </AdminTableCell>
                  <AdminTableCell className="hidden md:table-cell">
                    <span className="text-xs text-muted-foreground">
                      {article.author?.first_name} {article.author?.last_name}
                    </span>
                  </AdminTableCell>
                  <AdminTableCell className="hidden lg:table-cell">
                    <span className="text-xs text-muted-foreground">{article.category?.name ?? '—'}</span>
                  </AdminTableCell>
                  <AdminTableCell className="hidden sm:table-cell"><StatusBadge status={article.status} /></AdminTableCell>
                  <AdminTableCell className="hidden sm:table-cell">
                    <span className="text-xs text-muted-foreground">
                      {new Date(article.created_at).toLocaleDateString('fr-FR')}
                    </span>
                  </AdminTableCell>
                  <AdminTableCell className="text-right">
                    <div className="flex items-center justify-end gap-1">
                      {article.status === 'PENDING' && <>
                        <ActionButton icon={<CheckCircle className="h-3.5 w-3.5" />} title="Approuver" onClick={() => approveMut.mutate(article.article_id)} variant="success" />
                        <ActionButton icon={<XCircle    className="h-3.5 w-3.5" />} title="Rejeter"   onClick={() => rejectMut.mutate(article.article_id)}  variant="danger" />
                      </>}
                      {article.status === 'PUBLISHED' &&
                        <ActionButton icon={<Archive className="h-3.5 w-3.5" />} title="Archiver" onClick={() => archiveMut.mutate(article.article_id)} variant="warning" />}
                      <ActionButton
                        icon={<Edit   className="h-3.5 w-3.5" />}
                        title="Modifier"
                        onClick={() => { setSelectedArticle(article); setIsFormOpen(true); }}
                      />
                      <ActionButton
                        icon={<Trash2 className="h-3.5 w-3.5" />}
                        title="Supprimer"
                        onClick={() => setDeleteTarget(article)}
                        variant="danger"
                      />
                    </div>
                  </AdminTableCell>
                </AdminTableRow>
              ))}
            </AdminTableBody>
          </AdminTable>
        )}
      </div>

      {/* Article form dialog */}
      <Dialog open={isFormOpen} onOpenChange={setIsFormOpen}>
        <DialogContent className="max-w-5xl max-h-[92vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>{selectedArticle ? "Modifier l'article" : 'Rédiger un article'}</DialogTitle>
            <DialogDescription>
              {selectedArticle ? "Modifiez les informations de l'article." : 'Remplissez le formulaire pour créer un article.'}
            </DialogDescription>
          </DialogHeader>
          <ArticleForm
            article={selectedArticle}
            onSuccess={() => { setIsFormOpen(false); invalidate(); }}
            onCancel={() => { setIsFormOpen(false); setSelectedArticle(undefined); }}
          />
        </DialogContent>
      </Dialog>

      {/* Delete confirm */}
      <AlertDialog open={!!deleteTarget} onOpenChange={open => !open && setDeleteTarget(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Supprimer «{deleteTarget?.title}» ?</AlertDialogTitle>
            <AlertDialogDescription>
              Cet article sera définitivement supprimé et ne pourra pas être récupéré.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Annuler</AlertDialogCancel>
            <AlertDialogAction
              className="bg-destructive hover:bg-destructive/90"
              onClick={() => deleteTarget && deleteMut.mutate(deleteTarget.article_id)}
            >
              Supprimer
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
