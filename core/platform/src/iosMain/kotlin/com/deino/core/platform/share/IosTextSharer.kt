package com.deino.core.platform.share

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard
import platform.UIKit.UIWindow

internal class IosTextSharer : TextSharer {
    override fun copy(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun share(text: String) {
        val window = UIApplication.sharedApplication.windows.firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } as? UIWindow
        var presenter = window?.rootViewController ?: return
        while (presenter.presentedViewController != null) {
            presenter = presenter.presentedViewController!!
        }
        val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        presenter.presentViewController(sheet, animated = true, completion = null)
    }
}
