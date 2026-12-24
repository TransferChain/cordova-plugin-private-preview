import UIKit
#if canImport(Cordova)
import Cordova
#endif

/// Covers the app while its scene is inactive, so the app switcher shows no vault content.
@objc(PrivatePreview)
final class PrivatePreview: CDVPlugin {
    @MainActor private(set) var cover: UIWindow?

    override func pluginInitialize() {
        NotificationCenter.default.addObserver(self, selector: #selector(show),
            name: UIScene.willDeactivateNotification, object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(hide),
            name: UIScene.didActivateNotification, object: nil)
    }
    deinit { NotificationCenter.default.removeObserver(self) }

    @MainActor @objc private func show(_ notification: Notification) {
        guard cover == nil, let scene = notification.object as? UIWindowScene else { return }
        // A separate window also covers alerts and the in-app browser window.
        let window = UIWindow(windowScene: scene)
        let content = UIViewController()
        content.view.backgroundColor = .systemBackground
        window.rootViewController = content
        window.windowLevel = .alert + 1
        window.isHidden = false
        cover = window
    }

    @MainActor @objc private func hide(_ notification: Notification) {
        cover?.isHidden = true
        cover = nil
    }
}
