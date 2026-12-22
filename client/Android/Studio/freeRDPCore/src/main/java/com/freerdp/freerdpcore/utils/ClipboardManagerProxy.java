package com.freerdp.freerdpcore.utils;

import android.annotation.TargetApi;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;

public abstract class ClipboardManagerProxy
{

	public static ClipboardManagerProxy getClipboardManager(Context ctx)
	{
		if (VERSION.SDK_INT < VERSION_CODES.HONEYCOMB)
			return new PreHCClipboardManager(ctx);
		else
			return new HCClipboardManager(ctx);
	}

	public abstract void setClipboardData(String data);

	public abstract void addClipboardChangedListener(OnClipboardChangedListener listener);

	public abstract void removeClipboardboardChangedListener(OnClipboardChangedListener listener);

	public abstract void getPrimaryClipManually();

	public interface OnClipboardChangedListener
	{
		void onClipboardChanged(String data);
	}

	private static class PreHCClipboardManager extends ClipboardManagerProxy
	{

		public PreHCClipboardManager(Context ctx)
		{
		}

		@Override public void setClipboardData(String data)
		{
		}

		@Override public void addClipboardChangedListener(OnClipboardChangedListener listener)
		{
		}

		@Override
		public void removeClipboardboardChangedListener(OnClipboardChangedListener listener)
		{
		}

		@Override public void getPrimaryClipManually()
		{
		}
	}

	@TargetApi(11)
	private static class HCClipboardManager
	    extends ClipboardManagerProxy implements ClipboardManager.OnPrimaryClipChangedListener
	{
		private final ClipboardManager mClipboardManager;
		private volatile OnClipboardChangedListener mListener;
		private final Object mLastSetLock = new Object();
		private String mLastSetData;

		public HCClipboardManager(Context ctx)
		{
			mClipboardManager = (ClipboardManager)ctx.getSystemService(Context.CLIPBOARD_SERVICE);
		}

		@Override public void setClipboardData(String data)
		{
			if (mClipboardManager == null)
				return;
			final String value = data == null ? "" : data;
			synchronized (mLastSetLock)
			{
				mLastSetData = value;
			}
			try
			{
				mClipboardManager.setPrimaryClip(ClipData.newPlainText("rdp-clipboard", value));
			}
			catch (Exception e)
			{
				// Clipboard access may be denied while the app is in the background.
			}
		}

		private boolean consumeSelfUpdate(String data)
		{
			synchronized (mLastSetLock)
			{
				if (mLastSetData == null)
					return false;
				final boolean self = mLastSetData.equals(data);
				mLastSetData = null;
				return self;
			}
		}

		@Override public void onPrimaryClipChanged()
		{
			if (mClipboardManager == null)
				return;

			String data = null;
			try
			{
				ClipData clip = mClipboardManager.getPrimaryClip();

				if (clip != null && clip.getItemCount() > 0)
				{
					CharSequence cs = clip.getItemAt(0).getText();
					if (cs != null)
						data = cs.toString();
				}
			}
			catch (Exception e)
			{
				// Reading the clip may fail if the app has no focus or permission.
				return;
			}

			// Ignore the echo triggered by our own setClipboardData() call so the
			// remote clipboard is not sent straight back to the server.
			if (data != null && consumeSelfUpdate(data))
				return;

			final OnClipboardChangedListener listener = mListener;
			if (listener != null)
			{
				listener.onClipboardChanged(data);
			}
		}

		@Override public void addClipboardChangedListener(OnClipboardChangedListener listener)
		{
			mListener = listener;
			if (mClipboardManager != null)
				mClipboardManager.addPrimaryClipChangedListener(this);
		}

		@Override
		public void removeClipboardboardChangedListener(OnClipboardChangedListener listener)
		{
			mListener = null;
			if (mClipboardManager != null)
				mClipboardManager.removePrimaryClipChangedListener(this);
		}

		@Override public void getPrimaryClipManually()
		{
			onPrimaryClipChanged();
		}
	}
}
