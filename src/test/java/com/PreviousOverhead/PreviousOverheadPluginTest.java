package com.PreviousOverhead;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class PreviousOverheadPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(PreviousOverheadPlugin.class);
		RuneLite.main(args);
	}
}