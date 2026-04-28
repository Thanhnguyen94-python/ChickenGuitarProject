package app.chickenguitar.android.view.dialog.tremoloBar;

import app.chickenguitar.song.models.effects.TGEffectTremoloBar;

public class TGTremoloBarPreset{

	private String name;
	private TGEffectTremoloBar tremoloBar;

	public TGTremoloBarPreset(String name, TGEffectTremoloBar tremoloBar){
		this.name = name;
		this.tremoloBar = tremoloBar;
	}

	public TGEffectTremoloBar getTremoloBar() {
		return this.tremoloBar;
	}

	public String getName() {
		return this.name;
	}
}