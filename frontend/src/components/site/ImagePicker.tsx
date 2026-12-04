import { useRef, useState } from "react"

import { SearchInput } from "@/components/admin/AdminComponents"
import { Loader2, Upload } from "@/components/icons"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { ACCEPTED_IMAGES, useLibraryImages, useUploadImages } from "@/hooks/useLibrary"
import { assetUrl } from "@/lib/assets"
import { builtinPhotos } from "@/lib/photos"

interface ImagePickerProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  /** The chosen picture: an address of the library, or the name of a photo shipped with the site. */
  onPick: (value: string, name: string) => void
}

interface TileProps {
  src?: string
  name: string
  onClick: () => void
}

function Tile({ src, name, onClick }: TileProps) {
  return (
    <button type="button" onClick={onClick} className="group flex flex-col gap-1.5 text-left">
      <span className="block aspect-[4/3] overflow-hidden rounded-xl bg-secondary ring-accent ring-offset-2 transition-[box-shadow] group-hover:ring-2 group-focus-visible:ring-2">
        <img src={src} alt="" loading="lazy" className="size-full object-cover" />
      </span>
      <span className="truncate text-xs text-muted-foreground">{name}</span>
    </button>
  )
}

/** Choosing a picture: one of the library, one imported from the computer, or one of the originals. */
export function ImagePicker({ open, onOpenChange, onPick }: ImagePickerProps) {
  const [search, setSearch] = useState("")
  const input = useRef<HTMLInputElement>(null)
  const library = useLibraryImages(search, open)
  const upload = useUploadImages()

  const pick = (value: string, name: string) => {
    onPick(value, name)
    onOpenChange(false)
  }

  const importFile = (files: FileList | null) => {
    const file = files?.[0]
    if (file) upload.mutate([file], { onSuccess: ([kept]) => pick(kept.url, kept.name) })
    if (input.current) input.current.value = ""
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="flex max-h-[90dvh] max-w-4xl flex-col gap-4 rounded-2xl">
        <DialogHeader>
          <DialogTitle>Choisir une image</DialogTitle>
          <DialogDescription>Reprenez une image de la galerie ou importez-en une depuis votre ordinateur.</DialogDescription>
        </DialogHeader>
        <div className="flex flex-col gap-2 sm:flex-row">
          <SearchInput value={search} onChange={setSearch} placeholder="Rechercher dans la galerie" className="flex-1" />
          <Button type="button" variant="accent" className="h-11 rounded-full" disabled={upload.isPending} onClick={() => input.current?.click()}>
            {upload.isPending ? <Loader2 className="size-4" /> : <Upload />} Importer depuis l'ordinateur
          </Button>
          <input ref={input} type="file" accept={ACCEPTED_IMAGES} hidden onChange={(event) => importFile(event.target.files)} />
        </div>
        <div className="-mx-1 flex-1 overflow-y-auto px-1 py-1">
          <h3 className="mb-2 font-sans text-sm font-semibold tracking-normal">Galerie</h3>
          {library.isError && <p className="text-sm text-destructive">La galerie n'a pas pu être chargée.</p>}
          {!library.isLoading && !library.isError && library.images.length === 0 && (
            <p className="text-sm text-muted-foreground">{search ? "Aucune image à ce nom." : "La galerie est encore vide."}</p>
          )}
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
            {library.images.map((image) => (
              <Tile key={image.image_id} src={assetUrl(image.url)} name={image.name} onClick={() => pick(image.url, image.name)} />
            ))}
          </div>
          {library.hasNextPage && (
            <Button type="button" variant="outline" className="mt-3 w-full rounded-full" disabled={library.isFetchingNextPage} onClick={() => library.fetchNextPage()}>
              Voir plus
            </Button>
          )}
          {!search && (
            <>
              <h3 className="mt-6 mb-2 font-sans text-sm font-semibold tracking-normal">Photos d'origine du site</h3>
              <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
                {builtinPhotos.map((photo) => (
                  <Tile key={photo.name} src={photo.url} name={photo.name} onClick={() => pick(photo.name, photo.name)} />
                ))}
              </div>
            </>
          )}
        </div>
      </DialogContent>
    </Dialog>
  )
}
