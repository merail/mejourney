package merail.life.data.impl.server

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import merail.life.data.api.IServerRepository
import merail.life.data.api.model.ContentModel
import merail.life.data.api.model.HomeElementModel
import merail.life.data.impl.BuildConfig
import merail.life.domain.ServerConstants
import javax.inject.Inject

internal class ServerRepository @Inject constructor(
    private val serverApi: ServerApi,
) : IServerRepository {

    override suspend fun loadCovers() = withContext(Dispatchers.IO) {
        serverApi.getCovers().map {
            HomeElementModel(
                id = it.id,
                year = it.year,
                country = it.country,
                place = it.place,
                title = it.title,
                description = it.description,
                imageUrl = it.imageUrl.toFullImageUrl(),
            )
        }
    }

    override suspend fun loadContent(
        coverId: String,
    ) = withContext(Dispatchers.IO) {
        serverApi.getContent(coverId).let {
            ContentModel(
                id = it.id,
                title = it.title,
                text = it.body,
                imagesUrls = it.imagesUrls.map { imageUrl ->
                    imageUrl.toFullImageUrl()
                },
            )
        }
    }

    private fun String.toFullImageUrl(): String {
        val domain = BuildConfig.DOMAIN_URL
        val hasScheme = domain.startsWith(ServerConstants.HTTP_URL_PREFIX) ||
            domain.startsWith(ServerConstants.HTTPS_URL_PREFIX)
        return (if (hasScheme) domain else ServerConstants.HTTPS_URL_PREFIX + domain) + this
    }
}
