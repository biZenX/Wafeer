package com.wafeer.app.data.csv

import java.security.MessageDigest

internal fun MessageDigest.hexDigest(): String = digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
