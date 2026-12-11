package com.kaer.ksunext.di

import coil.ImageLoader
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import me.zhanghai.android.appiconloader.coil.AppIconFetcher
import me.zhanghai.android.appiconloader.coil.AppIconKeyer
import okhttp3.Cache
import okhttp3.OkHttpClient
import com.kaer.ksunext.BuildConfig
import com.kaer.ksunext.data.AppSettingsRepository
import com.kaer.ksunext.data.application.ApplicationControlRepository
import com.kaer.ksunext.data.application.DynamicManagerRepository
import com.kaer.ksunext.data.count.CountRepository
import com.kaer.ksunext.data.download.DownloadRepository
import com.kaer.ksunext.data.file.ModuleFileRepository
import com.kaer.ksunext.data.flash.FlashRepository
import com.kaer.ksunext.data.kernel.KernelRepository
import com.kaer.ksunext.data.kernel.UmountRepository
import com.kaer.ksunext.data.logging.BugreportRepository
import com.kaer.ksunext.data.logging.SulogRepository
import com.kaer.ksunext.data.module.ModuleActionRepository
import com.kaer.ksunext.data.module.ModuleCatalogRepository
import com.kaer.ksunext.data.module.ModuleIconRepository
import com.kaer.ksunext.data.module.ModulePreferencesRepository
import com.kaer.ksunext.data.module.ModuleReleaseRepository
import com.kaer.ksunext.data.module.ModuleRepository
import com.kaer.ksunext.data.module.RepositorySourceStore
import com.kaer.ksunext.data.module.registry.KernelSuRegistryRepository
import com.kaer.ksunext.data.network.NetworkRequestRepository
import com.kaer.ksunext.data.network.NetworkStatusRepository
import com.kaer.ksunext.data.network.WebResourceRepository
import com.kaer.ksunext.data.packageinfo.AppIconDataSource
import com.kaer.ksunext.data.packageinfo.InstalledPackageCache
import com.kaer.ksunext.data.packageinfo.InstalledPackageRepository
import com.kaer.ksunext.data.packageinfo.RootServiceRepository
import com.kaer.ksunext.data.packageinfo.SuperUserRepository
import com.kaer.ksunext.data.profile.ProfileRepository
import com.kaer.ksunext.data.profile.ProfileTemplateRepository
import com.kaer.ksunext.data.script.ScriptRepository
import com.kaer.ksunext.data.settings.LocaleHelper
import com.kaer.ksunext.data.settings.LocaleRepository
import com.kaer.ksunext.data.settings.SettingsPlatformRepository
import com.kaer.ksunext.data.shell.KsuCliRepository
import com.kaer.ksunext.data.shell.ShortcutRepository
import com.kaer.ksunext.data.startup.ApplicationInitializationRepository
import com.kaer.ksunext.data.startup.StartupRepository
import com.kaer.ksunext.data.susfs.SuSFSConfigHelper
import com.kaer.ksunext.data.susfs.SuSFSRepository
import com.kaer.ksunext.data.system.HomeRuntimeRepository
import com.kaer.ksunext.data.system.HomeStateRepository
import com.kaer.ksunext.data.text.HanziToPinyin
import com.kaer.ksunext.data.theme.MonetCompatColorSource
import com.kaer.ksunext.data.theme.ThemeRepository
import com.kaer.ksunext.data.update.ManagerUpdateRepository
import com.kaer.ksunext.data.webui.WebUiRepository
import com.kaer.ksunext.domain.text.TextTransliterator
import com.kaer.ksunext.domain.usecase.AddModuleRepositoryUseCase
import com.kaer.ksunext.domain.usecase.AddUmountPathUseCase
import com.kaer.ksunext.domain.usecase.ApplyLanguageUseCase
import com.kaer.ksunext.domain.usecase.BackupAllowlistUseCase
import com.kaer.ksunext.domain.usecase.CalculateInstalledModuleSizeUseCase
import com.kaer.ksunext.domain.usecase.CheckFlashModuleMountUseCase
import com.kaer.ksunext.domain.usecase.CheckManagerUpdateUseCase
import com.kaer.ksunext.domain.usecase.CleanSulogUseCase
import com.kaer.ksunext.domain.usecase.ClearDynamicManagerUseCase
import com.kaer.ksunext.domain.usecase.ConfigureSuLogUseCase
import com.kaer.ksunext.domain.usecase.ControlAppUseCase
import com.kaer.ksunext.domain.usecase.DeleteProfileTemplateUseCase
import com.kaer.ksunext.domain.usecase.EnableSulogUseCase
import com.kaer.ksunext.domain.usecase.EnqueueDownloadUseCase
import com.kaer.ksunext.domain.usecase.EnqueueManagerUpdateUseCase
import com.kaer.ksunext.domain.usecase.EnsureManagerInstalledUseCase
import com.kaer.ksunext.domain.usecase.ExecuteFlashOperationUseCase
import com.kaer.ksunext.domain.usecase.ExecuteModuleActionUseCase
import com.kaer.ksunext.domain.usecase.ExportProfileTemplatesUseCase
import com.kaer.ksunext.domain.usecase.ExtractModuleIdUseCase
import com.kaer.ksunext.domain.usecase.ExtractModuleNameUseCase
import com.kaer.ksunext.domain.usecase.FetchRemoteTextUseCase
import com.kaer.ksunext.domain.usecase.GenerateBugreportUseCase
import com.kaer.ksunext.domain.usecase.GetAppProfileUseCase
import com.kaer.ksunext.domain.usecase.GetAppSepolicyUseCase
import com.kaer.ksunext.domain.usecase.GetBooleanPreferenceUseCase
import com.kaer.ksunext.domain.usecase.GetCatalogModuleUseCase
import com.kaer.ksunext.domain.usecase.GetDefaultUmountModulesUseCase
import com.kaer.ksunext.domain.usecase.GetHomeBasicInfoUseCase
import com.kaer.ksunext.domain.usecase.GetInstallEnvironmentUseCase
import com.kaer.ksunext.domain.usecase.GetKernelFeatureSettingsUseCase
import com.kaer.ksunext.domain.usecase.GetKernelStatusUseCase
import com.kaer.ksunext.domain.usecase.GetLastScriptRunUseCase
import com.kaer.ksunext.domain.usecase.GetManagerRuntimeInfoUseCase
import com.kaer.ksunext.domain.usecase.GetModuleReadmeUseCase
import com.kaer.ksunext.domain.usecase.GetModuleReleaseDetailsUseCase
import com.kaer.ksunext.domain.usecase.GetModuleUpdateChangelogUseCase
import com.kaer.ksunext.domain.usecase.GetPlatformFeatureStatusUseCase
import com.kaer.ksunext.domain.usecase.GetProfileTemplateUseCase
import com.kaer.ksunext.domain.usecase.GetStringPreferenceUseCase
import com.kaer.ksunext.domain.usecase.GetStringSetPreferenceUseCase
import com.kaer.ksunext.domain.usecase.GetSuSFSStatusUseCase
import com.kaer.ksunext.domain.usecase.GetSuperUserAppGroupUseCase
import com.kaer.ksunext.domain.usecase.ImportAllowlistUseCase
import com.kaer.ksunext.domain.usecase.ImportProfileTemplatesUseCase
import com.kaer.ksunext.domain.usecase.InitializeApplicationUseCase
import com.kaer.ksunext.domain.usecase.IsCatalogModuleCurrentUseCase
import com.kaer.ksunext.domain.usecase.IsLateLoadModeUseCase
import com.kaer.ksunext.domain.usecase.IsModuleUriAccessibleUseCase
import com.kaer.ksunext.domain.usecase.IsNetworkAvailableUseCase
import com.kaer.ksunext.domain.usecase.IsSoftRebootPreferredUseCase
import com.kaer.ksunext.domain.usecase.IsSystemLanguageSettingsUseCase
import com.kaer.ksunext.domain.usecase.LaunchSystemLanguageSettingsUseCase
import com.kaer.ksunext.domain.usecase.LoadModuleIconUseCase
import com.kaer.ksunext.domain.usecase.LoadSettingsPlatformUseCase
import com.kaer.ksunext.domain.usecase.ObserveAssetDownloadUseCase
import com.kaer.ksunext.domain.usecase.ObserveCatalogModulesUseCase
import com.kaer.ksunext.domain.usecase.ObserveDownloadUseCase
import com.kaer.ksunext.domain.usecase.ObserveDynamicManagerStateUseCase
import com.kaer.ksunext.domain.usecase.ObserveInstalledModulesUseCase
import com.kaer.ksunext.domain.usecase.ObserveKernelFlashUseCase
import com.kaer.ksunext.domain.usecase.ObserveModuleCatalogRefreshingUseCase
import com.kaer.ksunext.domain.usecase.ObserveProfileTemplateOfflineUseCase
import com.kaer.ksunext.domain.usecase.ObserveProfileTemplateRefreshingUseCase
import com.kaer.ksunext.domain.usecase.ObserveProfileTemplatesUseCase
import com.kaer.ksunext.domain.usecase.ObserveRepositorySourcesUseCase
import com.kaer.ksunext.domain.usecase.ObserveStartupStateUseCase
import com.kaer.ksunext.domain.usecase.ObserveSulogStateUseCase
import com.kaer.ksunext.domain.usecase.ObserveSuperUserStateUseCase
import com.kaer.ksunext.domain.usecase.ObserveUmountStateUseCase
import com.kaer.ksunext.domain.usecase.PeekOneshotScriptUseCase
import com.kaer.ksunext.domain.usecase.PrepareScriptUseCase
import com.kaer.ksunext.domain.usecase.RebootUseCase
import com.kaer.ksunext.domain.usecase.RefreshDynamicManagerUseCase
import com.kaer.ksunext.domain.usecase.RefreshInstalledModulesUseCase
import com.kaer.ksunext.domain.usecase.RefreshModuleCatalogUseCase
import com.kaer.ksunext.domain.usecase.RefreshProfileTemplatesUseCase
import com.kaer.ksunext.domain.usecase.RefreshSulogUseCase
import com.kaer.ksunext.domain.usecase.RefreshSuperUsersUseCase
import com.kaer.ksunext.domain.usecase.RefreshUmountPathsUseCase
import com.kaer.ksunext.domain.usecase.ReleaseScriptUseCase
import com.kaer.ksunext.domain.usecase.RemoveModuleRepositoryUseCase
import com.kaer.ksunext.domain.usecase.RemovePreferenceUseCase
import com.kaer.ksunext.domain.usecase.RemoveUmountPathUseCase
import com.kaer.ksunext.domain.usecase.RenameModuleRepositoryUseCase
import com.kaer.ksunext.domain.usecase.ResolveModuleUpdateUseCase
import com.kaer.ksunext.domain.usecase.RunScriptUseCase
import com.kaer.ksunext.domain.usecase.SaveModuleActionLogUseCase
import com.kaer.ksunext.domain.usecase.SaveProfileTemplateUseCase
import com.kaer.ksunext.domain.usecase.SelectDynamicManagerUseCase
import com.kaer.ksunext.domain.usecase.SetAppProfileUseCase
import com.kaer.ksunext.domain.usecase.SetAppSepolicyUseCase
import com.kaer.ksunext.domain.usecase.SetBooleanPreferenceUseCase
import com.kaer.ksunext.domain.usecase.SetDefaultUmountModulesUseCase
import com.kaer.ksunext.domain.usecase.SetKernelUmountEnabledUseCase
import com.kaer.ksunext.domain.usecase.SetManualDynamicManagerUseCase
import com.kaer.ksunext.domain.usecase.SetModuleEnabledUseCase
import com.kaer.ksunext.domain.usecase.SetModuleRemovedUseCase
import com.kaer.ksunext.domain.usecase.SetSelinuxHideEnabledUseCase
import com.kaer.ksunext.domain.usecase.SetShellSuAdbOnlyEnabledUseCase
import com.kaer.ksunext.domain.usecase.SetStringPreferenceUseCase
import com.kaer.ksunext.domain.usecase.SetStringSetPreferenceUseCase
import com.kaer.ksunext.domain.usecase.SetSuEnabledUseCase
import com.kaer.ksunext.domain.usecase.StartKernelFlashUseCase
import com.kaer.ksunext.domain.usecase.SuSFSConfigUseCase
import com.kaer.ksunext.domain.usecase.TakeModuleUriPermissionUseCase
import com.kaer.ksunext.domain.usecase.TransliterateTextUseCase
import com.kaer.ksunext.domain.usecase.UpdateAppearanceUseCase
import com.kaer.ksunext.domain.usecase.UpdateCachedModuleEnabledUseCase
import com.kaer.ksunext.domain.usecase.UpdatePlatformSettingUseCase
import com.kaer.ksunext.domain.usecase.ValidateSepolicyUseCase
import com.kaer.ksunext.ui.activity.util.ThemeUtils
import com.kaer.ksunext.ui.component.ZipFileDetector
import com.kaer.ksunext.ui.theme.BackgroundManager
import com.kaer.ksunext.ui.theme.CardConfig
import com.kaer.ksunext.ui.theme.ThemeConfig
import com.kaer.ksunext.ui.util.Shortcut
import com.kaer.ksunext.ui.viewmodel.AppProfileViewModel
import com.kaer.ksunext.ui.viewmodel.DynamicManagerViewModel
import com.kaer.ksunext.ui.viewmodel.ExecuteModuleActionViewModel
import com.kaer.ksunext.ui.viewmodel.FlashViewModel
import com.kaer.ksunext.ui.viewmodel.HomeViewModel
import com.kaer.ksunext.ui.viewmodel.InstallViewModel
import com.kaer.ksunext.ui.viewmodel.KernelFlashViewModel
import com.kaer.ksunext.ui.viewmodel.MainIntentViewModel
import com.kaer.ksunext.ui.viewmodel.ModuleDetailViewModel
import com.kaer.ksunext.ui.viewmodel.ModuleRepoViewModel
import com.kaer.ksunext.ui.viewmodel.ModuleViewModel
import com.kaer.ksunext.ui.viewmodel.RepositorySourcesViewModel
import com.kaer.ksunext.ui.viewmodel.ScriptRunViewModel
import com.kaer.ksunext.ui.viewmodel.SettingsViewModel
import com.kaer.ksunext.ui.viewmodel.SuSFSViewModel
import com.kaer.ksunext.ui.viewmodel.SulogViewModel
import com.kaer.ksunext.ui.viewmodel.SuperUserViewModel
import com.kaer.ksunext.ui.viewmodel.TemplateEditorViewModel
import com.kaer.ksunext.ui.viewmodel.TemplateViewModel
import com.kaer.ksunext.ui.viewmodel.UmountManagerScreenViewModel
import com.kaer.ksunext.ui.webui.MonetColorsProvider
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val applicationScopeQualifier = named("applicationScope")

val coreModule = module {
    single<CoroutineScope>(applicationScopeQualifier) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
    single {
        OkHttpClient.Builder()
            .cache(Cache(File(androidApplication().cacheDir, "okhttp"), 10L * 1024L * 1024L))
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "EasySU/${BuildConfig.VERSION_CODE}")
                        .header("Accept-Language", Locale.getDefault().toLanguageTag())
                        .build(),
                )
            }
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build()
    }
    single {
        val application = androidApplication()
        val iconSize = application.resources.getDimensionPixelSize(android.R.dimen.app_icon_size)
        ImageLoader.Builder(application)
            .components {
                add(AppIconKeyer())
                add(AppIconFetcher.Factory(iconSize, false, application))
            }
            .build()
    }
}

val repositoryModule = module {
    single { KsuCliRepository(androidApplication()) }
    singleOf(::CountRepository)
    singleOf(::InstalledPackageCache)
    singleOf(::AppIconDataSource)
    singleOf(::RootServiceRepository)
    singleOf(::InstalledPackageRepository)
    single {
        SuperUserRepository(
            application = get(),
            cache = get(),
            installedPackageRepository = get(),
            profileRepository = get(),
            applicationScope = get(applicationScopeQualifier),
        )
    }
    single {
        AppSettingsRepository(
            context = androidApplication(),
            applicationScope = get(applicationScopeQualifier),
        )
    }
    singleOf(::StartupRepository)
    single {
        ApplicationInitializationRepository(
            application = get(),
            imageLoader = get(),
            applicationScope = get(applicationScopeQualifier),
            flashRepository = get(),
            ksuCliRepository = get(),
        )
    }
    singleOf(::ManagerUpdateRepository)
    singleOf(::ApplicationControlRepository)
    singleOf(::DownloadRepository)
    single { FlashRepository(get(), get(applicationScopeQualifier), get(), get()) }
    singleOf(::KernelRepository)
    singleOf(::HomeRuntimeRepository)
    singleOf(::HomeStateRepository)
    singleOf(::NetworkStatusRepository)
    singleOf(::NetworkRequestRepository)
    singleOf(::DynamicManagerRepository)
    singleOf(::SulogRepository)
    singleOf(::BugreportRepository)
    singleOf(::UmountRepository)
    singleOf(::ModuleCatalogRepository)
    single { ModuleReleaseRepository(get(), get(applicationScopeQualifier)) }
    singleOf(::ModuleIconRepository)
    single { KernelSuRegistryRepository(get(), get(), get(), get()) }
    singleOf(::RepositorySourceStore)
    singleOf(::ModuleRepository)
    singleOf(::ModulePreferencesRepository)
    singleOf(::ModuleActionRepository)
    single { ScriptRepository(androidApplication(), get(), get(applicationScopeQualifier)) }
    singleOf(::WebResourceRepository)
    singleOf(::WebUiRepository)
    singleOf(::ModuleFileRepository)
    singleOf(::ProfileRepository)
    singleOf(::ProfileTemplateRepository)
    singleOf(::SuSFSConfigHelper)
    singleOf(::SuSFSRepository)
    singleOf(::MonetCompatColorSource)
    singleOf(::ThemeRepository)
    single {
        val themeRepository = get<ThemeRepository>()
        ThemeConfig(themeRepository::defaultSeedColor)
    }
    singleOf(::CardConfig)
    singleOf(::BackgroundManager)
    singleOf(::ThemeUtils)
    singleOf(::LocaleHelper)
    singleOf(::LocaleRepository)
    singleOf(::SettingsPlatformRepository)
    singleOf(::ShortcutRepository)
    singleOf(::Shortcut)
    singleOf(::MonetColorsProvider)
    singleOf(::ZipFileDetector)
    single { HanziToPinyin.create() } bind TextTransliterator::class
}

val useCaseModule = module {
    factoryOf(::InitializeApplicationUseCase)
    factoryOf(::GetHomeBasicInfoUseCase)
    factoryOf(::IsNetworkAvailableUseCase)
    factoryOf(::LoadSettingsPlatformUseCase)
    factoryOf(::UpdateAppearanceUseCase)
    factoryOf(::UpdatePlatformSettingUseCase)
    factoryOf(::GetPlatformFeatureStatusUseCase)
    factoryOf(::IsSoftRebootPreferredUseCase)
    factoryOf(::CheckManagerUpdateUseCase)
    factoryOf(::EnsureManagerInstalledUseCase)
    factoryOf(::RebootUseCase)
    factoryOf(::EnqueueDownloadUseCase)
    factoryOf(::EnqueueManagerUpdateUseCase)
    factoryOf(::ObserveDownloadUseCase)
    factoryOf(::ObserveAssetDownloadUseCase)
    factoryOf(::GetKernelStatusUseCase)
    factoryOf(::GetInstallEnvironmentUseCase)
    factoryOf(::ExecuteFlashOperationUseCase)
    factoryOf(::CheckFlashModuleMountUseCase)
    factoryOf(::GetManagerRuntimeInfoUseCase)
    factoryOf(::GetKernelFeatureSettingsUseCase)
    factoryOf(::SetSuEnabledUseCase)
    factoryOf(::SetKernelUmountEnabledUseCase)
    factoryOf(::SetShellSuAdbOnlyEnabledUseCase)
    factoryOf(::ConfigureSuLogUseCase)
    factoryOf(::SetSelinuxHideEnabledUseCase)
    factoryOf(::SetDefaultUmountModulesUseCase)
    factoryOf(::IsLateLoadModeUseCase)
    factoryOf(::GetAppProfileUseCase)
    factoryOf(::SetAppProfileUseCase)
    factoryOf(::GetAppSepolicyUseCase)
    factoryOf(::SetAppSepolicyUseCase)
    factoryOf(::ControlAppUseCase)
    factoryOf(::ValidateSepolicyUseCase)
    factoryOf(::GetDefaultUmountModulesUseCase)
    factoryOf(::GetSuSFSStatusUseCase)
    factoryOf(::SuSFSConfigUseCase)
    factoryOf(::ApplyLanguageUseCase)
    factoryOf(::IsSystemLanguageSettingsUseCase)
    factoryOf(::LaunchSystemLanguageSettingsUseCase)
    factoryOf(::GenerateBugreportUseCase)
    factoryOf(::ObserveStartupStateUseCase)
    factoryOf(::GetSuperUserAppGroupUseCase)
    factoryOf(::ObserveCatalogModulesUseCase)
    factoryOf(::ObserveModuleCatalogRefreshingUseCase)
    factoryOf(::RefreshModuleCatalogUseCase)
    factoryOf(::GetCatalogModuleUseCase)
    factoryOf(::IsCatalogModuleCurrentUseCase)
    factoryOf(::GetModuleReadmeUseCase)
    factoryOf(::GetModuleReleaseDetailsUseCase)
    factoryOf(::LoadModuleIconUseCase)
    factoryOf(::ResolveModuleUpdateUseCase)
    factoryOf(::GetModuleUpdateChangelogUseCase)
    factoryOf(::ObserveRepositorySourcesUseCase)
    factoryOf(::AddModuleRepositoryUseCase)
    factoryOf(::RenameModuleRepositoryUseCase)
    factoryOf(::RemoveModuleRepositoryUseCase)
    factoryOf(::ObserveProfileTemplatesUseCase)
    factoryOf(::ObserveProfileTemplateRefreshingUseCase)
    factoryOf(::ObserveProfileTemplateOfflineUseCase)
    factoryOf(::RefreshProfileTemplatesUseCase)
    factoryOf(::GetProfileTemplateUseCase)
    factoryOf(::SaveProfileTemplateUseCase)
    factoryOf(::DeleteProfileTemplateUseCase)
    factoryOf(::ImportProfileTemplatesUseCase)
    factoryOf(::ExportProfileTemplatesUseCase)
    factoryOf(::GetBooleanPreferenceUseCase)
    factoryOf(::SetBooleanPreferenceUseCase)
    factoryOf(::GetStringPreferenceUseCase)
    factoryOf(::SetStringPreferenceUseCase)
    factoryOf(::GetStringSetPreferenceUseCase)
    factoryOf(::SetStringSetPreferenceUseCase)
    factoryOf(::ObserveDynamicManagerStateUseCase)
    factoryOf(::RefreshDynamicManagerUseCase)
    factoryOf(::SelectDynamicManagerUseCase)
    factoryOf(::SetManualDynamicManagerUseCase)
    factoryOf(::ClearDynamicManagerUseCase)
    factoryOf(::ObserveSulogStateUseCase)
    factoryOf(::RefreshSulogUseCase)
    factoryOf(::EnableSulogUseCase)
    factoryOf(::CleanSulogUseCase)
    factoryOf(::ObserveUmountStateUseCase)
    factoryOf(::RefreshUmountPathsUseCase)
    factoryOf(::AddUmountPathUseCase)
    factoryOf(::RemoveUmountPathUseCase)
    factoryOf(::ObserveKernelFlashUseCase)
    factoryOf(::StartKernelFlashUseCase)
    factoryOf(::RemovePreferenceUseCase)
    factoryOf(::ObserveSuperUserStateUseCase)
    factoryOf(::RefreshSuperUsersUseCase)
    factoryOf(::BackupAllowlistUseCase)
    factoryOf(::ImportAllowlistUseCase)
    factoryOf(::FetchRemoteTextUseCase)
    factoryOf(::IsModuleUriAccessibleUseCase)
    factoryOf(::TakeModuleUriPermissionUseCase)
    factoryOf(::ExtractModuleNameUseCase)
    factoryOf(::ExtractModuleIdUseCase)
    factoryOf(::ObserveInstalledModulesUseCase)
    factoryOf(::RefreshInstalledModulesUseCase)
    factoryOf(::CalculateInstalledModuleSizeUseCase)
    factoryOf(::UpdateCachedModuleEnabledUseCase)
    factoryOf(::ExecuteModuleActionUseCase)
    factoryOf(::PeekOneshotScriptUseCase)
    factoryOf(::PrepareScriptUseCase)
    factoryOf(::ReleaseScriptUseCase)
    factoryOf(::RunScriptUseCase)
    factoryOf(::GetLastScriptRunUseCase)
    factoryOf(::SaveModuleActionLogUseCase)
    factoryOf(::SetModuleEnabledUseCase)
    factoryOf(::SetModuleRemovedUseCase)
    factoryOf(::TransliterateTextUseCase)
}

val viewModelModule = module {
    viewModel { parameters -> ScriptRunViewModel(parameters[0], get(), get(), get(), get(), get()) }
    viewModel { parameters ->
        AppProfileViewModel(
            uid = parameters[0],
            packageName = parameters[1],
            getAppGroup = get(),
            getProfile = get(),
            getDefaultUmountModules = get(),
            setProfile = get(),
            getSepolicy = get(),
            setSepolicy = get(),
            controlApp = get(),
            validateSepolicy = get(),
        )
    }
    viewModelOf(::HomeViewModel)
    viewModelOf(::InstallViewModel)
    viewModelOf(::MainIntentViewModel)
    viewModelOf(::KernelFlashViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ModuleViewModel)
    viewModelOf(::SuperUserViewModel)
    viewModelOf(::SuSFSViewModel)
    viewModel { parameters -> ModuleRepoViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), parameters.getOrNull<String>()) }
    viewModel { parameters -> ModuleDetailViewModel(parameters[0], parameters[1], get(), get(), get(), get(), get(), get(), get()) }
    viewModelOf(::RepositorySourcesViewModel)
    viewModelOf(::TemplateViewModel)
    viewModel { parameters ->
        TemplateEditorViewModel(
            templateId = parameters[0],
            readOnly = parameters[1],
            isCreation = parameters[2],
            getTemplate = get(),
            saveTemplate = get(),
            deleteTemplate = get(),
        )
    }
    viewModelOf(::SulogViewModel)
    viewModelOf(::DynamicManagerViewModel)
    viewModelOf(::FlashViewModel)
    viewModelOf(::UmountManagerScreenViewModel)
    viewModel { parameters ->
        ExecuteModuleActionViewModel(
            moduleId = parameters[0],
            executeModuleAction = get(),
            saveModuleActionLog = get(),
        )
    }
}

val appModules = listOf(coreModule, repositoryModule, useCaseModule, viewModelModule)
