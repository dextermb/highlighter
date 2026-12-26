package com.dextermb.highlighter.tracker;

public interface Alerts
{
	void sound(int soundId, int volume);

	void notify(String message);
}
