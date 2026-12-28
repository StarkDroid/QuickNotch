#!/usr/bin/perl
use strict;
use warnings;
use DynaLoader;

@ARGV == 1 or die "usage: $0 <artwork-bridge.dylib>\n";
my ($dylib) = @ARGV;
my $handle = DynaLoader::dl_load_file($dylib, 0)
    or die "cannot load artwork helper: $dylib\n";
my $symbol = DynaLoader::dl_find_symbol($handle, "qn_artwork_get")
    or die "entry point qn_artwork_get not found in $dylib\n";
DynaLoader::dl_install_xsub("main::qn_artwork_get", $symbol);
{
    no strict "refs";
    &{"main::qn_artwork_get"}();
}
