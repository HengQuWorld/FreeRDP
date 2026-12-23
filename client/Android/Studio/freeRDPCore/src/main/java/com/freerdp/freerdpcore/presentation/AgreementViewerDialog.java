package com.freerdp.freerdpcore.presentation;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import com.freerdp.freerdpcore.R;

/** Read-only viewer for the privacy policy and user agreement. */
public class AgreementViewerDialog extends Dialog
{
	private final int titleResId;
	private final String assetName;

	public AgreementViewerDialog(Context context, int titleResId, String assetName)
	{
		super(context, R.style.Theme_Main);
		this.titleResId = titleResId;
		this.assetName = assetName;
	}

	public static void show(Context context, int titleResId, String assetName)
	{
		new AgreementViewerDialog(context, titleResId, assetName).show();
	}

	@Override protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.dialog_agreement_viewer);
		setCancelable(true);
		setCanceledOnTouchOutside(true);

		TextView titleView = findViewById(R.id.agreement_viewer_title);
		TextView contentView = findViewById(R.id.agreement_viewer_text);
		Button closeButton = findViewById(R.id.agreement_viewer_close);

		titleView.setText(titleResId);

		String content = AgreementsConsentDialog.loadAssetText(getContext(), assetName);
		if (content == null || content.isEmpty())
			contentView.setText(R.string.agreement_load_failed);
		else
			contentView.setText(AgreementsConsentDialog.stripMarkdownFormatting(content));

		closeButton.setOnClickListener(v -> dismiss());

		Window window = getWindow();
		if (window != null)
		{
			window.setLayout(
			    (int)(getContext().getResources().getDisplayMetrics().widthPixels * 0.92),
			    (int)(getContext().getResources().getDisplayMetrics().heightPixels * 0.88));
		}
	}
}
