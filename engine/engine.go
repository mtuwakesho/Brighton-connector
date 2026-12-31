package engine

import "runtime"

// Version lets the app check that the Go engine is loaded.
func Version() string {
	return "Engine ready (" + runtime.Version() + ")"
}
