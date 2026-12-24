import XCTest
import UIKit
import Cordova
@testable import NativeCryptoPlugins

final class PrivatePreviewPluginTests: XCTestCase {
    @MainActor
    func testCoverFollowsSceneActivity() throws {
        guard let scene = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene }).first else {
            throw XCTSkip("The test host has no window scene")
        }
        let plugin = PrivatePreview()
        plugin.pluginInitialize()
        let center = NotificationCenter.default

        center.post(name: UIScene.willDeactivateNotification, object: scene)
        let cover = try XCTUnwrap(plugin.cover)
        XCTAssertFalse(cover.isHidden)
        XCTAssertTrue(cover.windowScene === scene)
        XCTAssertGreaterThan(cover.windowLevel, .alert)
        XCTAssertEqual(cover.rootViewController?.view.backgroundColor, .systemBackground)

        center.post(name: UIScene.willDeactivateNotification, object: scene)
        XCTAssertTrue(plugin.cover === cover)

        center.post(name: UIScene.didActivateNotification, object: scene)
        XCTAssertNil(plugin.cover)
        XCTAssertTrue(cover.isHidden)
    }
}
