package zouitel.neighborhood.database.di

import androidx.room.Room
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.lazyModule
import zouitel.neighborhood.database.database.Database
import zouitel.neighborhood.database.backup.BackupArchiveManager
import zouitel.neighborhood.database.database.TagsCallback
import zouitel.neighborhood.database.embedding.LocalNoteEmbeddingIndexer
import zouitel.neighborhood.database.embedding.LocalSemanticSearch
import zouitel.neighborhood.database.embedding.LocalSemanticSearchRepository
import zouitel.neighborhood.domain.repository.SemanticSearchRepository
import zouitel.neighborhood.ai.embedding.EmbeddingGemmaModelInstaller
import zouitel.neighborhood.ai.embedding.EmbeddingGemmaProvider
import zouitel.neighborhood.ai.embedding.TextEmbeddingProvider
import zouitel.neighborhood.database.datasourceImpl.AssistantDatasourceImpl
import zouitel.neighborhood.database.datasourceImpl.ConversationDatasourceImpl
import zouitel.neighborhood.database.datasourceImpl.DataDataSourceImpl
import zouitel.neighborhood.database.datasourceImpl.LinkDataSourceImpl
import zouitel.neighborhood.database.datasourceImpl.ManagedFileDatasourceImpl
import zouitel.neighborhood.database.datasourceImpl.McpDatasourceImpl
import zouitel.neighborhood.database.datasourceImpl.ModelDatasourceImpl
import zouitel.neighborhood.database.datasourceImpl.NoteAndTagDataSourceImpl
import zouitel.neighborhood.database.datasourceImpl.NoteDataSourceImpl
import zouitel.neighborhood.database.datasourceImpl.ProviderDatasourceImpl
import zouitel.neighborhood.database.datasourceImpl.TagDataSourceImpl
import zouitel.neighborhood.database.mapper.AssistantMapper
import zouitel.neighborhood.database.mapper.ConversationMapper
import zouitel.neighborhood.database.mapper.DataMapper
import zouitel.neighborhood.database.mapper.LinkMapper
import zouitel.neighborhood.database.mapper.ManagedFileMapper
import zouitel.neighborhood.database.mapper.McpMapper
import zouitel.neighborhood.database.mapper.ModelMapper
import zouitel.neighborhood.database.mapper.NoteAndTagMapper
import zouitel.neighborhood.database.mapper.NoteMapper
import zouitel.neighborhood.database.mapper.ProviderMapper
import zouitel.neighborhood.database.mapper.TagMapper
import zouitel.neighborhood.repository.datasource.AssistantDatasource
import zouitel.neighborhood.repository.datasource.ConversationDatasource
import zouitel.neighborhood.repository.datasource.DataDataSource
import zouitel.neighborhood.repository.datasource.LinkDataSource
import zouitel.neighborhood.repository.datasource.ManagedFileDatasource
import zouitel.neighborhood.repository.datasource.McpDatasource
import zouitel.neighborhood.repository.datasource.ModelDatasource
import zouitel.neighborhood.repository.datasource.NoteAndTagDataSource
import zouitel.neighborhood.repository.datasource.NoteDataSource
import zouitel.neighborhood.repository.datasource.ProviderDatasource
import zouitel.neighborhood.repository.datasource.TagDataSource
import zouitel.neighborhood.security.encrition.FileEncryption

val databaseLazyModule = lazyModule {
    //DataSource.
    single { BackupArchiveManager(androidContext(), get()) }
    single { EmbeddingGemmaModelInstaller(androidContext()) }
    single<TextEmbeddingProvider> {
        EmbeddingGemmaProvider(get<EmbeddingGemmaModelInstaller>().modelFile)
    }
    factoryOf(::LocalNoteEmbeddingIndexer)
    factory { LocalSemanticSearch(get(), get()) }
    singleOf(::LocalSemanticSearchRepository) bind SemanticSearchRepository::class
    singleOf(::DataDataSourceImpl) bind DataDataSource::class
    singleOf(::NoteDataSourceImpl) bind NoteDataSource::class
    singleOf(::LinkDataSourceImpl) bind LinkDataSource::class
    singleOf(::TagDataSourceImpl) bind TagDataSource::class
    singleOf(::NoteAndTagDataSourceImpl) bind NoteAndTagDataSource::class
    singleOf(::AssistantDatasourceImpl) bind AssistantDatasource::class
    singleOf(::ConversationDatasourceImpl) bind ConversationDatasource::class
    singleOf(::ModelDatasourceImpl) bind ModelDatasource::class
    singleOf(::ProviderDatasourceImpl) bind ProviderDatasource::class
    singleOf(::ManagedFileDatasourceImpl) bind ManagedFileDatasource::class
    singleOf(::McpDatasourceImpl) bind McpDatasource::class

    //Dao's.
    single { get<Database>().getNoteDao() }
    single { get<Database>().getLabelDao() }
    single { get<Database>().getNoteAndLabelDao() }
    single { get<Database>().getEntityDao() }
    single { get<Database>().getLinkDao() }
    single { get<Database>().assistantDao() }
    single { get<Database>().conversationDao() }
    single { get<Database>().modelDao() }
    single { get<Database>().providerDao() }
    single { get<Database>().noteEmbeddingDao() }
    single { get<Database>().managedFileDao() }
    single { get<Database>().mcpDao() }

    //Mappers
    factoryOf(::DataMapper)
    factoryOf(::LinkMapper)
    factoryOf(::TagMapper)
    factoryOf(::NoteAndTagMapper)
    factoryOf(::AssistantMapper)
    factoryOf(::ConversationMapper)
    factoryOf(::ModelMapper)
    factoryOf(::ProviderMapper)
    factory {
        NoteMapper(get(), get())
    }
    factoryOf(::ManagedFileMapper)
    factoryOf(::McpMapper)

    //Database.
    single {
        lateinit var db: Database
        db = Room.databaseBuilder(
            androidContext(),
            Database::class.java,
            "jetnote_database"
        )
            .openHelperFactory(SupportOpenHelperFactory(FileEncryption(androidContext()).getCrypticPass()))
            .addMigrations(Database.MIGRATION_11_12, Database.MIGRATION_12_13, Database.MIGRATION_13_14, Database.MIGRATION_14_15)
            .fallbackToDestructiveMigration(false)
            .fallbackToDestructiveMigrationOnDowngrade(false)
            .addCallback(TagsCallback { db })
            .build()
        db
    }
}