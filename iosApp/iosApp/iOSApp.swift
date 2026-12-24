import Shared
import SwiftUI

@main
struct iOSApp: App {
    init() {
        IosAppKt.startApp(
            environment: Self.infoValue("AppEnvironment"),
            versionName: Self.infoValue("CFBundleShortVersionString"),
            buildNumber: Self.infoValue("CFBundleVersion")
        )
    }

    var body: some Scene {
        WindowGroup {
            ComposeView()
                .ignoresSafeArea()
        }
    }

    private static func infoValue(_ key: String) -> String {
        Bundle.main.object(forInfoDictionaryKey: key) as? String ?? ""
    }
}

private struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
