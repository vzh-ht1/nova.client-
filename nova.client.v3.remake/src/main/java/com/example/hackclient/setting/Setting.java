package com.example.hackclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting {
	public final String name;

	protected Setting(String name) {
		this.name = name;
	}

	public abstract JsonElement save();

	public abstract void load(JsonElement e);

	public static class Bool extends Setting {
		public boolean value;

		public Bool(String name, boolean def) {
			super(name);
			this.value = def;
		}

		@Override public JsonElement save() { return new JsonPrimitive(value); }
		@Override public void load(JsonElement e) { value = e.getAsBoolean(); }
	}

	public static class Num extends Setting {
		public double value;
		public final double min, max, step;

		public Num(String name, double def, double min, double max, double step) {
			super(name);
			this.value = def;
			this.min = min;
			this.max = max;
			this.step = step;
		}

		public void set(double v) {
			v = Math.round(v / step) * step;
			value = Math.max(min, Math.min(max, v));
		}

		public int i() { return (int) Math.round(value); }
		public float f() { return (float) value; }

		public String display() {
			return step >= 1 ? String.valueOf((int) Math.round(value)) : String.format("%.2f", value);
		}

		@Override public JsonElement save() { return new JsonPrimitive(value); }
		@Override public void load(JsonElement e) { set(e.getAsDouble()); }
	}

	public static class Mode extends Setting {
		public final String[] modes;
		public int index;

		public Mode(String name, String... modes) {
			super(name);
			this.modes = modes;
		}

		public String get() { return modes[index]; }
		public boolean is(String s) { return modes[index].equals(s); }
		public void cycle(int dir) { index = (index + dir + modes.length) % modes.length; }

		@Override public JsonElement save() { return new JsonPrimitive(get()); }
		@Override public void load(JsonElement e) {
			String s = e.getAsString();
			for (int i = 0; i < modes.length; i++) if (modes[i].equals(s)) index = i;
		}
	}
}
