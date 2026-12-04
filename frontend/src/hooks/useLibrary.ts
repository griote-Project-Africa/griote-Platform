import { useInfiniteQuery, useMutation, useQueryClient } from "@tanstack/react-query"
import { toast } from "sonner"

import { apiMessage } from "@/lib/errors"
import { prepareImage } from "@/lib/images"
import { getLibraryImages, uploadLibraryImage } from "@/services/site.service"

const LIBRARY = "library"

/** The pictures of the library, page after page. */
export function useLibraryImages(search: string, enabled = true) {
  const query = useInfiniteQuery({
    queryKey: [LIBRARY, search],
    queryFn: ({ pageParam }) => getLibraryImages(pageParam, search),
    initialPageParam: 1,
    getNextPageParam: (last) => (last.page + 1 < last.totalPages ? last.page + 2 : undefined),
    enabled,
  })
  return { ...query, images: query.data?.pages.flatMap((page) => page.content) ?? [], total: query.data?.pages[0]?.totalElements ?? 0 }
}

export function useRefreshLibrary() {
  const client = useQueryClient()
  return () => client.invalidateQueries({ queryKey: [LIBRARY] })
}

/** Sends pictures from the computer to the library, one after the other. */
export function useUploadImages() {
  const refresh = useRefreshLibrary()
  return useMutation({
    mutationFn: async (files: File[]) => {
      const kept = []
      for (const file of files) kept.push(await uploadLibraryImage(await prepareImage(file), file.name.replace(/\.[^.]*$/, "")))
      return kept
    },
    onError: (error) => toast.error(apiMessage(error, "L'image n'a pas pu être importée.")),
    onSettled: refresh,
  })
}

export const ACCEPTED_IMAGES = "image/jpeg,image/png,image/webp,image/gif"
